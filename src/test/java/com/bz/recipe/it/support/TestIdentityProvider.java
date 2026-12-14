package com.bz.recipe.it.support;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.time.Instant;
import java.util.Date;
import java.util.List;

public final class TestIdentityProvider {

    private static final String JWKS_PATH = "/jwks";
    private static final String AUDIENCE = "recipe-api";
    private static final WireMockServer SERVER = new WireMockServer(0);
    private static final RSAKey SIGNING_KEY = generateRsaKey();

    static {
        SERVER.start();
    }

    private TestIdentityProvider() {
    }

    public static String jwkSetUri() {
        return SERVER.baseUrl() + JWKS_PATH;
    }

    public static String issuer() {
        return SERVER.baseUrl();
    }

    public static String audience() {
        return AUDIENCE;
    }

    public static void resetAndStubJwks() {
        SERVER.resetAll();
        SERVER.stubFor(get(JWKS_PATH).willReturn(okJson(new JWKSet(SIGNING_KEY.toPublicJWK()).toString())));
    }

    public static String bearerToken(
        String userId,
        String... roles
    ) {
        return bearerTokenWith(issuer(), AUDIENCE, userId, roles);
    }

    public static String bearerTokenWith(
        String issuer,
        String audience,
        String userId,
        String... roles
    ) {
        try {
            var claims = new JWTClaimsSet.Builder()
                .subject(userId)
                .issuer(issuer)
                .audience(audience)
                .issueTime(Date.from(Instant.now()))
                .expirationTime(Date.from(Instant.now().plusSeconds(3600)));
            if (roles.length > 0) {
                claims.claim("roles", List.of(roles));
            }
            var jwt = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(SIGNING_KEY.getKeyID()).build(),
                claims.build()
            );
            jwt.sign(new RSASSASigner(SIGNING_KEY));
            return jwt.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }

    private static RSAKey generateRsaKey() {
        try {
            return new RSAKeyGenerator(2048).keyID("it-key").generate();
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }
}
