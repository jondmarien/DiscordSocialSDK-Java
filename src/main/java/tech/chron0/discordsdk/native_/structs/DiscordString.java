package tech.chron0.discordsdk.native_.structs;

import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * JNA mapping for the Discord Social SDK's {@code Discord_String} struct.
 * <p>
 * Layout (from C):
 * <pre>
 * struct Discord_String {
 *     const char* ptr;
 *     size_t size;
 * };
 * </pre>
 */
public class DiscordString extends Structure {

    public Pointer ptr;
    public long size;

    public DiscordString() {
        super();
    }

    /**
     * Creates a {@link DiscordString} from a Java string, encoding as UTF-8.
     * The returned struct holds a native memory pointer that must remain valid
     * for the duration of the native call.
     * <p>
     * The struct is passed by pointer (matching C's {@code Discord_String*}).
     *
     * @param value the Java string to convert
     * @return a struct suitable for passing to native functions (by pointer)
     */
    public static DiscordString from(String value) {
        DiscordString str = new DiscordString();
        if (value == null) {
            str.ptr = Pointer.NULL;
            str.size = 0;
            return str;
        }
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        Memory mem = new Memory(bytes.length);
        mem.write(0, bytes, 0, bytes.length);

        str.ptr = mem;
        str.size = bytes.length;
        return str;
    }

    /**
     * Reads this struct back into a Java string.
     *
     * @return the decoded UTF-8 string, or null if the pointer is null
     */
    public String toJavaString() {
        if (ptr == null || ptr == Pointer.NULL || size == 0) {
            return null;
        }
        byte[] bytes = ptr.getByteArray(0, (int) size);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    @Override
    protected List<String> getFieldOrder() {
        return List.of("ptr", "size");
    }

    public static class ByValue extends DiscordString implements Structure.ByValue {}

    public static class ByReference extends DiscordString implements Structure.ByReference {}
}
