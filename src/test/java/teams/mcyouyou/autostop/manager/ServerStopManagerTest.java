package teams.mcyouyou.autostop.manager;

import net.minecraft.server.MinecraftServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

/**
 * Verifies ServerStopManager correctly calls server.halt(false).
 */
@ExtendWith(MockitoExtension.class)
class ServerStopManagerTest {

    @Mock(answer = Answers.RETURNS_MOCKS)
    private MinecraftServer server;

    @Test
    void shutdown_callsHaltFalse() {
        ServerStopManager.shutdown(server, "Idle timeout");

        verify(server).halt(false);
    }

    @Test
    void shutdown_callsHaltOncePerCall() {
        ServerStopManager.shutdown(server, "First");
        ServerStopManager.shutdown(server, "Second");

        verify(server, times(2)).halt(false);
    }
}
