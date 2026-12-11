package qro.core.bienesRaices.security;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias para CookieService")
class CookieServiceTest {

    private CookieService cookieService;

    @BeforeEach
    void setUp() {
        cookieService = new CookieService();
        ReflectionTestUtils.setField(cookieService, "accessCookieName", "ACCESS_TOKEN");
        ReflectionTestUtils.setField(cookieService, "refreshCookieName", "REFRESH_TOKEN");
        ReflectionTestUtils.setField(cookieService, "cookieSecure", false);
        ReflectionTestUtils.setField(cookieService, "sameSite", "Lax");
        ReflectionTestUtils.setField(cookieService, "accessTokenExpiration", 900000L);
        ReflectionTestUtils.setField(cookieService, "refreshTokenExpiration", 604800000L);
    }

    @Test
    @DisplayName("Crear cookie de Access Token con directivas de seguridad adecuadas")
    void testCreateAccessTokenCookie() {
        ResponseCookie cookie = cookieService.createAccessTokenCookie("jwt-sample-token");
        assertNotNull(cookie);
        assertEquals("ACCESS_TOKEN", cookie.getName());
        assertEquals("jwt-sample-token", cookie.getValue());
        assertTrue(cookie.isHttpOnly());
        assertFalse(cookie.isSecure());
        assertEquals("/", cookie.getPath());
        assertEquals("Lax", cookie.getSameSite());
        assertEquals(900, cookie.getMaxAge().getSeconds());
    }

    @Test
    @DisplayName("Crear cookie de Refresh Token")
    void testCreateRefreshTokenCookie() {
        ResponseCookie cookie = cookieService.createRefreshTokenCookie("refresh-sample-token");
        assertNotNull(cookie);
        assertEquals("REFRESH_TOKEN", cookie.getName());
        assertEquals("refresh-sample-token", cookie.getValue());
        assertTrue(cookie.isHttpOnly());
        assertEquals(604800, cookie.getMaxAge().getSeconds());
    }

    @Test
    @DisplayName("Añadir cookies de autenticación a la respuesta HTTP")
    void testAddAuthCookies() {
        MockHttpServletResponse response = new MockHttpServletResponse();
        cookieService.addAuthCookies(response, "acc-token", "ref-token");

        var headers = response.getHeaders(HttpHeaders.SET_COOKIE);
        assertNotNull(headers);
        assertEquals(2, headers.size());
        assertTrue(headers.stream().anyMatch(h -> h.contains("ACCESS_TOKEN=acc-token")));
        assertTrue(headers.stream().anyMatch(h -> h.contains("REFRESH_TOKEN=ref-token")));
    }

    @Test
    @DisplayName("Limpiar cookies de autenticación en la respuesta HTTP")
    void testClearAuthCookies() {
        MockHttpServletResponse response = new MockHttpServletResponse();
        cookieService.clearAuthCookies(response);

        var headers = response.getHeaders(HttpHeaders.SET_COOKIE);
        assertNotNull(headers);
        assertEquals(2, headers.size());
        assertTrue(headers.stream().anyMatch(h -> h.contains("Max-Age=0") && h.contains("ACCESS_TOKEN=")));
        assertTrue(headers.stream().anyMatch(h -> h.contains("Max-Age=0") && h.contains("REFRESH_TOKEN=")));
    }

    @Test
    @DisplayName("Extraer Access Token desde Cookie")
    void testExtractAccessTokenFromCookie() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("ACCESS_TOKEN", "token-from-cookie"));

        String extracted = cookieService.extractAccessToken(request);
        assertEquals("token-from-cookie", extracted);
    }

    @Test
    @DisplayName("Extraer Access Token desde header Authorization Bearer cuando no hay cookie")
    void testExtractAccessTokenFromHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer bearer-header-token");

        String extracted = cookieService.extractAccessToken(request);
        assertEquals("bearer-header-token", extracted);
    }

    @Test
    @DisplayName("Extraer Refresh Token desde Cookie")
    void testExtractRefreshToken() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("REFRESH_TOKEN", "my-refresh-cookie"));

        String extracted = cookieService.extractRefreshToken(request);
        assertEquals("my-refresh-cookie", extracted);
    }

    @Test
    @DisplayName("Retornar null si no existen cookies ni headers")
    void testExtractTokensNull() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        assertNull(cookieService.extractAccessToken(request));
        assertNull(cookieService.extractRefreshToken(request));
    }
}
