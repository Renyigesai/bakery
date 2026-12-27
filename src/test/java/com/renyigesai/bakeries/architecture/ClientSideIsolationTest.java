package com.renyigesai.bakeries.architecture;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 基于 ASM 字节码扫描的双端隔离静态检查测试。
 * <p>
 * 扫描主源码编译产物中的公共类，拦截对 {@code net.minecraft.client.*} 的未隔离直接引用，
 * 防止在专用服务端（Dedicated Server）环境下触发 {@link ClassNotFoundException} 或 {@link NoClassDefFoundError}。
 */
@DisplayName("字节码双端隔离静态检查")
class ClientSideIsolationTest {

    private static final String CLIENT_INTERNAL_PREFIX = "net/minecraft/client/";
    private static final String ONLY_IN_DESC = "Lnet/minecraftforge/api/distmarker/OnlyIn;";
    private static final String EVENT_BUS_SUBSCRIBER_DESC = "Lnet/minecraftforge/fml/common/Mod$EventBusSubscriber;";
    private static final String JEI_PLUGIN_DESC = "Lmezz/jei/api/JeiPlugin;";

    /**
     * 明确的客户端专用包前缀，默认放行。
     */
    private static final Set<String> ALLOWED_CLIENT_PACKAGE_PREFIXES = Set.of(
            "com/renyigesai/bakeries/client/",
            "com/renyigesai/bakeries/compat/jei/"
    );

    /**
     * 位于公共包下但本身仅在客户端渲染/界面注册路径中使用的已知客户端专用类（尚未迁入 client 包）。
     */
    private static final Set<String> KNOWN_CLIENT_ONLY_CLASSES = Set.of(
            "com/renyigesai/bakeries/block/cake/CakeRollProcessingBlockEntityRender",
            "com/renyigesai/bakeries/block/sofa/SofaEntity$SofaEntityRender",
            "com/renyigesai/bakeries/inventory/blender/BlenderScreen",
            "com/renyigesai/bakeries/inventory/fermentation_barrel/FermentationBarrelScreen",
            "com/renyigesai/bakeries/inventory/fermentation_box/FermentationBoxScreen",
            "com/renyigesai/bakeries/util/measurer/ClientUtilsMeasurer"
    );

    /**
     * 当前代码库中已知待后续多人联机专项 PR 修复的公共类客户端引用基线。
     * <p>
     * 任何新增的公共类客户端引用都会导致测试失败；当下方任一项在后续 PR 中修复完毕后，
     * 应同步从此基线集合中移除以逐步收紧检查门禁。
     */
    private static final Set<String> LEGACY_VIOLATION_BASELINE = Set.of(
            "com/renyigesai/bakeries/BakeriesMod",
            "com/renyigesai/bakeries/api/MouseFix",
            "com/renyigesai/bakeries/network/FluidSyncS2CPacket",
            "com/renyigesai/bakeries/util/TextUtils"
    );

    @Test
    @DisplayName("公共编译产物中不应新增未隔离的 net.minecraft.client.* 直接引用")
    void commonClassesMustNotIntroduceNewClientReferences() throws IOException {
        Path classesDir = resolveMainClassesDir();
        assertTrue(Files.isDirectory(classesDir), "未找到主源码编译输出目录: " + classesDir);

        Set<String> clientMixins = loadClientMixinInternalNames(resolveMainResourcesDir());
        Map<String, Set<String>> detectedViolations = scanDirectory(classesDir, clientMixins);

        Map<String, Set<String>> unexpectedViolations = new TreeMap<>();
        for (Map.Entry<String, Set<String>> entry : detectedViolations.entrySet()) {
            if (!LEGACY_VIOLATION_BASELINE.contains(entry.getKey())) {
                unexpectedViolations.put(entry.getKey(), entry.getValue());
            }
        }

        assertTrue(unexpectedViolations.isEmpty(), () -> formatViolationReport(unexpectedViolations));
    }

    @Test
    @DisplayName("自检：当非客户端公共类直接引用 net.minecraft.client.Minecraft 时应稳定检出并报告违规类名")
    void scannerDetectsSyntheticClientReferenceInCommonClass() {
        String fakeCommonClass = "com/renyigesai/bakeries/common/LeakyCommonHelper";
        byte[] bytecode = generateLeakyClassBytecode(fakeCommonClass);

        ClassScanResult result = scanClassBytes(bytecode);

        assertFalse(result.isClientRestricted(), "模拟公共类不应被识别为客户端专用类");
        assertTrue(result.clientReferences.contains("net/minecraft/client/Minecraft"),
                "扫描器应检出对 net/minecraft/client/Minecraft 的直接引用，实际结果: " + result.clientReferences);

        Map<String, Set<String>> reportMap = Map.of(result.internalName, result.clientReferences);
        String report = formatViolationReport(reportMap);
        assertTrue(report.contains("com.renyigesai.bakeries.common.LeakyCommonHelper"),
                "违规报告应明确包含违规类名，实际报告:\n" + report);
        assertTrue(report.contains("net.minecraft.client.Minecraft"),
                "违规报告应明确包含引用的客户端目标类名，实际报告:\n" + report);
    }

    private static Path resolveMainClassesDir() {
        String configured = System.getProperty("bakeries.mainClassesDir");
        if (configured != null && !configured.isBlank()) {
            return Path.of(configured);
        }
        return Path.of("build", "classes", "java", "main");
    }

    private static Path resolveMainResourcesDir() {
        String configured = System.getProperty("bakeries.mainResourcesDir");
        if (configured != null && !configured.isBlank()) {
            return Path.of(configured);
        }
        return Path.of("src", "main", "resources");
    }

    private static Set<String> loadClientMixinInternalNames(Path resourcesDir) throws IOException {
        Set<String> result = new TreeSet<>();
        Path mixinConfig = resourcesDir.resolve("bakeries.mixins.json");
        if (!Files.isRegularFile(mixinConfig)) {
            return result;
        }
        try (Reader reader = Files.newBufferedReader(mixinConfig, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            String basePackage = root.has("package") ? root.get("package").getAsString().replace('.', '/') : "";
            if (root.has("client") && root.get("client").isJsonArray()) {
                JsonArray clientArray = root.getAsJsonArray("client");
                for (JsonElement element : clientArray) {
                    String relative = element.getAsString().replace('.', '/');
                    String full = basePackage.isEmpty() ? relative : basePackage + "/" + relative;
                    result.add(full);
                }
            }
        }
        return result;
    }

    private static Map<String, Set<String>> scanDirectory(Path classesDir, Set<String> clientMixins) throws IOException {
        Map<String, ClassScanResult> allResults = new TreeMap<>();
        try (Stream<Path> stream = Files.walk(classesDir)) {
            List<Path> classFiles = stream.filter(p -> p.toString().endsWith(".class")).toList();
            for (Path classFile : classFiles) {
                ClassScanResult scanResult = scanClassBytes(Files.readAllBytes(classFile));
                allResults.put(scanResult.internalName, scanResult);
            }
        }

        Map<String, Set<String>> violations = new TreeMap<>();
        for (ClassScanResult result : allResults.values()) {
            if (result.clientReferences.isEmpty()) {
                continue;
            }
            if (isAllowedClientClass(result, allResults, clientMixins)) {
                continue;
            }
            violations.put(result.internalName, result.clientReferences);
        }
        return violations;
    }

    private static boolean isAllowedClientClass(
            ClassScanResult result,
            Map<String, ClassScanResult> allResults,
            Set<String> clientMixins
    ) {
        String name = result.internalName;
        for (String prefix : ALLOWED_CLIENT_PACKAGE_PREFIXES) {
            if (name.startsWith(prefix)) {
                return true;
            }
        }
        if (result.isClientRestricted()) {
            return true;
        }
        if (clientMixins.contains(name) || KNOWN_CLIENT_ONLY_CLASSES.contains(name)) {
            return true;
        }
        // 若为内部类或匿名类，继承外层客户端专用类的隔离状态
        int dollarIndex = name.lastIndexOf('$');
        while (dollarIndex > 0) {
            String outerName = name.substring(0, dollarIndex);
            if (clientMixins.contains(outerName) || KNOWN_CLIENT_ONLY_CLASSES.contains(outerName)) {
                return true;
            }
            ClassScanResult outer = allResults.get(outerName);
            if (outer != null && outer.isClientRestricted()) {
                return true;
            }
            dollarIndex = outerName.lastIndexOf('$');
        }
        return false;
    }

    private static ClassScanResult scanClassBytes(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        ClassScanResult result = new ClassScanResult();
        reader.accept(new ClientReferenceScanner(result), ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        return result;
    }

    private static byte[] generateLeakyClassBytecode(String internalName) {
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cw.visit(Opcodes.V17, Opcodes.ACC_PUBLIC, internalName, null, "java/lang/Object", null);

        MethodVisitor init = cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null);
        init.visitCode();
        init.visitVarInsn(Opcodes.ALOAD, 0);
        init.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        init.visitInsn(Opcodes.RETURN);
        init.visitMaxs(1, 1);
        init.visitEnd();

        MethodVisitor leaky = cw.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "leakClient", "()Ljava/lang/Object;", null, null);
        leaky.visitCode();
        leaky.visitMethodInsn(Opcodes.INVOKESTATIC, "net/minecraft/client/Minecraft", "getInstance", "()Lnet/minecraft/client/Minecraft;", false);
        leaky.visitInsn(Opcodes.ARETURN);
        leaky.visitMaxs(1, 0);
        leaky.visitEnd();

        cw.visitEnd();
        return cw.toByteArray();
    }

    private static String formatViolationReport(Map<String, Set<String>> violations) {
        List<String> lines = new ArrayList<>();
        lines.add("检测到公共类存在未隔离的 net.minecraft.client.* 直接引用（可能导致专用服务端崩溃）：");
        for (Map.Entry<String, Set<String>> entry : violations.entrySet()) {
            String className = entry.getKey().replace('/', '.');
            String targets = entry.getValue().stream()
                    .map(s -> s.replace('/', '.'))
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("");
            lines.add(" - " + className + " -> [" + targets + "]");
        }
        return String.join(System.lineSeparator(), lines);
    }

    private static final class ClassScanResult {
        String internalName = "";
        boolean onlyInClient;
        boolean clientEventBusSubscriber;
        boolean jeiPlugin;
        final Set<String> clientReferences = new TreeSet<>();

        boolean isClientRestricted() {
            return onlyInClient || clientEventBusSubscriber || jeiPlugin;
        }
    }

    private static final class ClientReferenceScanner extends ClassVisitor {
        private final ClassScanResult result;

        ClientReferenceScanner(ClassScanResult result) {
            super(Opcodes.ASM9);
            this.result = result;
        }

        @Override
        public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
            result.internalName = name;
            recordInternalName(superName);
            if (interfaces != null) {
                for (String iface : interfaces) {
                    recordInternalName(iface);
                }
            }
        }

        @Override
        public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
            if (ONLY_IN_DESC.equals(descriptor)) {
                return new AnnotationVisitor(Opcodes.ASM9) {
                    @Override
                    public void visitEnum(String name, String desc, String value) {
                        if ("value".equals(name) && "CLIENT".equals(value)) {
                            result.onlyInClient = true;
                        }
                    }
                };
            }
            if (EVENT_BUS_SUBSCRIBER_DESC.equals(descriptor)) {
                return new AnnotationVisitor(Opcodes.ASM9) {
                    @Override
                    public AnnotationVisitor visitArray(String name) {
                        if ("value".equals(name)) {
                            return new AnnotationVisitor(Opcodes.ASM9) {
                                boolean hasClient;
                                boolean hasServer;

                                @Override
                                public void visitEnum(String n, String desc, String value) {
                                    if ("CLIENT".equals(value)) {
                                        hasClient = true;
                                    } else if ("DEDICATED_SERVER".equals(value)) {
                                        hasServer = true;
                                    }
                                }

                                @Override
                                public void visitEnd() {
                                    if (hasClient && !hasServer) {
                                        result.clientEventBusSubscriber = true;
                                    }
                                }
                            };
                        }
                        return null;
                    }
                };
            }
            if (JEI_PLUGIN_DESC.equals(descriptor)) {
                result.jeiPlugin = true;
            }
            return null;
        }

        @Override
        public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
            recordType(Type.getType(descriptor));
            return null;
        }

        @Override
        public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
            Type methodType = Type.getMethodType(descriptor);
            recordType(methodType.getReturnType());
            for (Type argType : methodType.getArgumentTypes()) {
                recordType(argType);
            }
            if (exceptions != null) {
                for (String ex : exceptions) {
                    recordInternalName(ex);
                }
            }

            return new MethodVisitor(Opcodes.ASM9) {
                @Override
                public void visitTypeInsn(int opcode, String type) {
                    recordInternalName(type);
                }

                @Override
                public void visitFieldInsn(int opcode, String owner, String fieldName, String fieldDesc) {
                    recordInternalName(owner);
                    recordType(Type.getType(fieldDesc));
                }

                @Override
                public void visitMethodInsn(int opcode, String owner, String methodName, String methodDesc, boolean isInterface) {
                    recordInternalName(owner);
                    Type descType = Type.getMethodType(methodDesc);
                    recordType(descType.getReturnType());
                    for (Type arg : descType.getArgumentTypes()) {
                        recordType(arg);
                    }
                }

                @Override
                public void visitInvokeDynamicInsn(String indyName, String indyDesc, Handle bsm, Object... bsmArgs) {
                    Type descType = Type.getMethodType(indyDesc);
                    recordType(descType.getReturnType());
                    for (Type arg : descType.getArgumentTypes()) {
                        recordType(arg);
                    }
                    for (Object arg : bsmArgs) {
                        if (arg instanceof Handle handle) {
                            recordInternalName(handle.getOwner());
                            recordType(Type.getType(handle.getDesc()));
                        } else if (arg instanceof Type typeArg) {
                            recordType(typeArg);
                        }
                    }
                }

                @Override
                public void visitLdcInsn(Object value) {
                    if (value instanceof Type typeVal) {
                        recordType(typeVal);
                    }
                }

                @Override
                public void visitMultiANewArrayInsn(String desc, int numDimensions) {
                    recordType(Type.getType(desc));
                }

                @Override
                public void visitTryCatchBlock(org.objectweb.asm.Label start, org.objectweb.asm.Label end, org.objectweb.asm.Label handler, String type) {
                    recordInternalName(type);
                }
            };
        }

        private void recordType(Type type) {
            if (type == null) {
                return;
            }
            if (type.getSort() == Type.ARRAY) {
                recordType(type.getElementType());
            } else if (type.getSort() == Type.OBJECT) {
                recordInternalName(type.getInternalName());
            } else if (type.getSort() == Type.METHOD) {
                recordType(type.getReturnType());
                for (Type arg : type.getArgumentTypes()) {
                    recordType(arg);
                }
            }
        }

        private void recordInternalName(String internalName) {
            if (internalName == null) {
                return;
            }
            if (internalName.startsWith("[")) {
                recordType(Type.getType(internalName));
                return;
            }
            if (internalName.startsWith(CLIENT_INTERNAL_PREFIX)) {
                result.clientReferences.add(internalName);
            }
        }
    }
}
