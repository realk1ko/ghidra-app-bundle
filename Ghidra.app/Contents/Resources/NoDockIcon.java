import java.lang.classfile.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.zip.ZipFile;

/**
 * Rewrites {@code ghidra.docking.util.LookAndFeelUtils.performPlatformSpecificFixups()}
 * to a no-op and writes the class into Ghidra's patch directory. Run this file
 * as follows: {@code java NoDockIcon.java <Docking.jar> <ghidra-install>/Ghidra/patch}
 */
public final class NoDockIcon {
    private static final String CLASS = "ghidra/docking/util/LookAndFeelUtils";
    private static final String METHOD = "performPlatformSpecificFixups";

    public static void main(String[] args) throws Exception {
        byte[] original;
        try (ZipFile jar = new ZipFile(args[0])) {
            var entry = Objects.requireNonNull(jar.getEntry(CLASS + ".class"), CLASS + " not in " + args[0]);

            original = jar.getInputStream(entry).readAllBytes();
        }

        ClassFile cf = ClassFile.of();
        ClassModel model = cf.parse(original);
        if (model.methods().stream().noneMatch(m -> m.methodName().equalsString(METHOD))) {
            throw new IllegalStateException(METHOD + " not found; Ghidra changed, update NoDockIcon.java");
        }

        CodeTransform dropBody = (cob, coe) -> {
        };
        byte[] patched = cf.transformClass(model, ClassTransform.transformingMethodBodies(
                m -> m.methodName().equalsString(METHOD),
                dropBody.andThen(CodeTransform.endHandler(CodeBuilder::return_))));

        var errors = cf.verify(patched);
        if (!errors.isEmpty()) {
            throw new IllegalStateException("verification failed: " + errors);
        }

        Path out = Path.of(args[1], CLASS + ".class");
        Files.createDirectories(out.getParent());
        Files.write(out, patched);
    }
}
