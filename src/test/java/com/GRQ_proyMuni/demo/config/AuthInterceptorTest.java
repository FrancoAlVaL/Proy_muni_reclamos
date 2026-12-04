package com.GRQ_proyMuni.demo.config;

import com.GRQ_proyMuni.demo.service.ReclamoService;
import com.GRQ_proyMuni.demo.service.RespuestaService;
import com.GRQ_proyMuni.demo.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AuthInterceptorTest {

    @Test
    void apiRequestIsDelegatedToSpringSecurityWithoutRequiringWebSession() throws Exception {
        UsuarioService usuarios = mock(UsuarioService.class);
        ReclamoService reclamos = mock(ReclamoService.class);
        RespuestaService respuestas = mock(RespuestaService.class);
        AuthInterceptor interceptor = new AuthInterceptor(usuarios, reclamos, respuestas);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        when(request.getRequestURI()).thenReturn("/api/v1/reclamos");
        when(request.getContextPath()).thenReturn("");

        assertTrue(interceptor.preHandle(request, response, new Object()));
        verifyNoInteractions(usuarios, reclamos, respuestas, response);
    }
}
