import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.jar.JarFile;
import org.objectweb.asm.*;

/** Apply only the presentation hooks to the pinned upstream distribution. */
public final class PortRelay implements Opcodes {
    static final String SHA = "026961bb2fcc42fc36885fdbe5840749f7f2ceee4fcd4d95886bf739be32f4d2";
    static final String ROOT = "com/loohp/interactivechatdiscordsrvaddon/";
    static final String HELPER = ROOT + "utils/DiscordItemNamePresentation";
    static final String COMPONENT = "Lcom/loohp/interactivechat/libs/net/kyori/adventure/text/Component;";
    static final String EVENT = "github/scarsz/discordsrv/api/events/DeathMessagePreProcessEvent";
    static final String TEXT = "(Ljava/lang/String;)Ljava/lang/String;";
    static final Map<String, String> NAMES = Map.of(
            "processGameMessage", "format", "getItemNameForDiscord", "format", "getToolTip", "formatForImage");

    public static void main(String[] args) throws Exception {
        Path source = Path.of(args[0]), classes = Path.of(args[1]);
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(source));
        if (!SHA.equals(HexFormat.of().formatHex(hash))) throw new IllegalArgumentException("Wrong addon build");
        Set<String> pending = new HashSet<>(NAMES.keySet());
        pending.addAll(List.of("translated", "untranslated", "onSlashCommand", "onListPlayers", "profile"));
        try (JarFile jar = new JarFile(source.toFile())) {
            for (String type : List.of("listeners/OutboundToDiscordEvents", "utils/DiscordItemStackUtils",
                    "listeners/DiscordCommands", "listeners/LegacyDiscordCommandEvents")) {
                String entry = ROOT + type + ".class";
                ClassReader reader = new ClassReader(jar.getInputStream(jar.getJarEntry(entry)));
                ClassWriter out = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
                reader.accept(new ClassVisitor(ASM9, out) {
                    public MethodVisitor visitMethod(int access, String name, String desc, String sig, String[] exceptions) {
                        MethodVisitor original = super.visitMethod(access, name, desc, sig, exceptions);
                        boolean death = name.equals("onDeathMessageSendPre");
                        boolean roster = name.equals("onSlashCommand") || name.equals("onListPlayers");
                        if (!roster && !death && !NAMES.containsKey(name)) return original;
                        return new MethodVisitor(ASM9, original) {
                            boolean translationFlag;

                            void mark(String hook) {
                                if (!pending.remove(hook)) throw new IllegalStateException("Duplicate " + hook);
                            }

                            public void visitFieldInsn(int op, String owner, String field, String descriptor) {
                                super.visitFieldInsn(op, owner, field, descriptor);
                                if (death && op == GETFIELD && field.equals("deathMessageTranslated")) translationFlag = true;
                            }

                            public void visitInsn(int opcode) {
                                // The false branch returns before the translated message is computed.
                                if (translationFlag && opcode == RETURN) {
                                    translationFlag = false;
                                    mark("untranslated");
                                    mv.visitVarInsn(ALOAD, 1);
                                    mv.visitInsn(DUP);
                                    mv.visitMethodInsn(INVOKEVIRTUAL, EVENT, "getDeathMessage", "()Ljava/lang/String;", false);
                                    mv.visitMethodInsn(INVOKESTATIC, HELPER, "formatPlainDeathMessage", TEXT, false);
                                    mv.visitMethodInsn(INVOKEVIRTUAL, EVENT, "setDeathMessage", "(Ljava/lang/String;)V", false);
                                }
                                super.visitInsn(opcode);
                            }

                            public void visitMethodInsn(int op, String owner, String method, String descriptor, boolean itf) {
                                // Filter after proxy/local collection but before the empty check, count, sort or render.
                                String guard = ROOT + "integration/PublicRoster";
                                if (roster && owner.equals("java/util/Map") && method.equals("isEmpty")) {
                                    mark(name);
                                    mv.visitInsn(DUP);
                                    mv.visitMethodInsn(INVOKESTATIC, guard, "filter", "(Ljava/util/Map;)V", false);
                                }
                                if (roster && owner.equals("com/loohp/interactivechat/objectholders/OfflineICPlayer")
                                        && method.equals("isOnline") && descriptor.equals("()Z")) {
                                    mark("profile");
                                    mv.visitMethodInsn(INVOKESTATIC, guard, "online", "(L" + owner + ";)Z", false);
                                    return;
                                }
                                if (death && owner.equals(EVENT) && method.equals("setDeathMessage")
                                        && descriptor.equals("(Ljava/lang/String;)V")) {
                                    mark("translated");
                                    mv.visitMethodInsn(INVOKESTATIC, HELPER, "formatPlainDeathMessage", TEXT, false);
                                }
                                super.visitMethodInsn(op, owner, method, descriptor, itf);
                                if (!death && owner.equals("com/loohp/interactivechat/utils/ItemStackUtils")
                                        && method.equals("getDisplayName")
                                        && descriptor.equals("(Lorg/bukkit/inventory/ItemStack;)" + COMPONENT)) {
                                    mark(name);
                                    mv.visitMethodInsn(INVOKESTATIC, HELPER, NAMES.get(name),
                                            "(" + COMPONENT + ")" + COMPONENT, false);
                                }
                            }
                        };
                    }
                }, 0);
                Path output = classes.resolve(entry);
                Files.createDirectories(output.getParent());
                Files.write(output, out.toByteArray());
            }
        }
        if (!pending.isEmpty()) throw new IllegalStateException("Missing hooks " + pending);
    }
}
