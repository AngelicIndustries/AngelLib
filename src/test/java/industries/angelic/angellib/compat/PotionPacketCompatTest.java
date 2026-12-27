package industries.angelic.angellib.compat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.ByteBuffer;

import org.junit.Test;

public class PotionPacketCompatTest {

    @Test
    public void detectsTruncationOnlyInTheWidenedPacket() {
        byte[] truncated = { 0, 0, 0, 1, 0, 0, 0, 1, 2, 0, 60 };
        assertTrue(PotionPacketCompat.isWidePacket(truncated, 1));
        assertFalse(PotionPacketCompat.preservesId(truncated));
        truncated[6] = 1;
        assertTrue(PotionPacketCompat.preservesId(truncated));
        assertFalse(PotionPacketCompat.isWidePacket(truncated, 1));
        truncated[8] = 3;
        assertFalse(PotionPacketCompat.isWidePacket(truncated, 257));
    }

    @Test
    public void recognizesEndlessIdsOnBothPackets() {
        byte[] apply = { 0, 0, 0, 1, -1, 2, 0, 60 };
        byte[] remove = { 0, 0, 0, 1, 1 };
        for (byte[] vanilla : new byte[][] { apply, remove }) {
            assertFalse(PotionPacketCompat.preservesId(vanilla));
            assertFalse(PotionPacketCompat.isWidePacket(vanilla, 1));
            byte[] extended = ByteBuffer.allocate(vanilla.length + 4)
                .put(vanilla)
                .putInt(257)
                .array();
            assertTrue(PotionPacketCompat.preservesId(extended));
            assertFalse(PotionPacketCompat.isWidePacket(extended, 1));
        }
    }
}
