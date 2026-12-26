package git.artdeell.voidlauncher.auth;

import git.artdeell.voidlauncher.auth.model.OAuthTokenResponse;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class VoidAuthUtilsTest {
    @Test
    public void parsesOAuthTokenFieldsUsingSerializedNames() {
        String json = "{\"access_token\":\"access\",\"refresh_token\":\"refresh\",\"expires_in\":3600}";
        OAuthTokenResponse response = VoidAuthUtils.GSON.fromJson(json, OAuthTokenResponse.class);

        assertEquals("access", response.accessToken);
        assertEquals("refresh", response.refreshToken);
        assertEquals(3600L, response.expiresIn);
    }

    @Test
    public void readsUtf8ResponseAndClosesInputStream() throws Exception {
        byte[] content = "Jogador São João".getBytes(StandardCharsets.UTF_8);
        TrackingInputStream input = new TrackingInputStream(new ByteArrayInputStream(content));

        assertEquals("Jogador São João", VoidAuthUtils.read(input));
        assertTrue(input.closed);
    }

    private static final class TrackingInputStream extends FilterInputStream {
        boolean closed;

        TrackingInputStream(InputStream delegate) {
            super(delegate);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }
}
