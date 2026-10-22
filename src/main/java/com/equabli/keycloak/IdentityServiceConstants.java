package com.equabli.keycloak;

import org.jboss.logging.Logger;
import org.keycloak.models.ClientModel;
import org.keycloak.models.RealmModel;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Single source of truth for every hardcoded constant used by this SPI — the identity-service
 * base URL, the static endpoint paths appended to it, the environment-variable override keys, and
 * the shared dev fallbacks.
 *
 * <p><b>Only the base URL changes between environments/tenants.</b> It resolves, in order:</p>
 * <ol>
 *   <li>the {@link #REALM_ATTR_BASE_URL} attribute on the current realm (Admin Console → Realm
 *       Settings → General → Attributes, or via {@code kcadm}) — lets one Keycloak server host
 *       multiple tenants/environments (realms) that each point at a different identity-service;</li>
 *   <li>the {@link #ENV_BASE_URL} env var on the Keycloak process — a server-wide default;</li>
 *   <li>{@link #DEFAULT_BASE_URL} — the dev fallback.</li>
 * </ol>
 * <p>Whichever wins supplies just the scheme + host, e.g. {@code https://dev.equabli.io} —
 * <em>not</em> a full URL. Each endpoint's full URL is then built by appending its static path
 * ({@link #resetMailUrl(RealmModel)}, {@link #setupMailUrl(RealmModel)},
 * {@link #postSetupRedirectUrl(RealmModel)}).</p>
 */
public final class IdentityServiceConstants {

    /**
     * Realm attribute supplying ONLY the base URL (scheme + host) for that realm, e.g.
     * {@code https://dev.equabli.io}. Takes precedence over {@link #ENV_BASE_URL} when set and
     * non-blank. Set via Admin Console → Realm Settings → General → Attributes, or {@code kcadm}.
     */
    public static final String REALM_ATTR_BASE_URL = "identityServiceBaseUrl";
    /**
     * Env var supplying ONLY the base URL (scheme + host), e.g. {@code https://dev.equabli.io}.
     * Server-wide fallback used when a realm has no {@link #REALM_ATTR_BASE_URL} attribute.
     */
    public static final String ENV_BASE_URL = "IDENTITY_SERVICE_BASE_URL";
    /**
     * Default base URL when neither {@link #REALM_ATTR_BASE_URL} nor {@link #ENV_BASE_URL} is set.
     */
    public static final String DEFAULT_BASE_URL = "https://dev2.equabli.io";
    /**
     * Reset-password mail callback path.
     */
    public static final String RESET_MAIL_PATH =
            "/identity-service/api/public/user/internal/reset-password-email";
    /**
     * Setup-password mail callback path (migrated / passwordless users).
     */
    public static final String SETUP_MAIL_PATH =
            "/identity-service/api/public/user/internal/setup-password-email";

    // ---- Static endpoint paths (appended to the base URL) -----------------------------------
    /**
     * Stable forwarder path the user lands on once UPDATE_PASSWORD (+ CONFIGURE_TOTP) completes; it
     * resolves the per-user instance URL by {@code uid} and 302-redirects. Shared by the setup and
     * reset flows.
     */
    public static final String POST_SETUP_REDIRECT_PATH =
            "/identity-service/api/public/user/post-setup-redirect";
    /**
     * Forwarder query param carrying the user's Keycloak id.
     */
    public static final String POST_SETUP_REDIRECT_PARAM_UID = "uid";
    /**
     * Forwarder query param carrying the Keycloak {@code clientId} the user started from; identity-service
     * redirects to that client's Home URL.
     */
    public static final String POST_SETUP_REDIRECT_PARAM_CID = "cid";
    /**
     * Shared secret sent as the {@code X-Internal-Secret} header on the mail callbacks.
     */
    public static final String ENV_MAIL_SECRET = "IDENTITY_SERVICE_RESET_MAIL_SECRET";
    /**
     * Client the reset action token is issued for; falls back to the realm name when unset.
     */
    public static final String ENV_RESET_CLIENT_ID = "IDENTITY_SERVICE_RESET_CLIENT_ID";

    // ---- Other environment-variable override keys -------------------------------------------
    /**
     * Per-user setup-mail cooldown, in seconds.
     */
    public static final String ENV_SETUP_MAIL_COOLDOWN_SECONDS = "IDENTITY_SERVICE_SETUP_MAIL_COOLDOWN_SECONDS";
    /**
     * DEV ONLY shared secret — always override via {@link #ENV_MAIL_SECRET} in real environments.
     */
    public static final String DEFAULT_SECRET = "testing123";
    /**
     * Default setup-mail cooldown when {@link #ENV_SETUP_MAIL_COOLDOWN_SECONDS} is unset.
     */
    public static final int DEFAULT_COOLDOWN_SECONDS = 900;

    // ---- Instance access (InstanceAccessAuthenticator) ---------------------------------------
    /**
     * Client attribute: comma-separated {@code data.client.client_id}s the Keycloak client serves. A client
     * without it (or blank) is not instance-restricted. Written by identity-service
     * ({@code PUT /users/instances/keycloak-client}).
     */
    public static final String CLIENT_ATTR_INSTANCE_CLIENT_IDS = "instanceClientIds";
    /**
     * Client attribute: the product the Keycloak client's site belongs to ({@code conf.product_service.short_name},
     * e.g. {@code EC}, {@code EN}). When set, only users granted a client in
     * {@link #CLIENT_ATTR_PRODUCT_CLIENT_IDS} may log in. Set through identity-service
     * ({@code PUT /users/instances/keycloak-client}).
     */
    public static final String CLIENT_ATTR_PRODUCT_CODE = "productCode";
    /**
     * Client attribute: comma-separated ids from {@link #CLIENT_ATTR_INSTANCE_CLIENT_IDS} whose client has an active
     * subscription to {@link #CLIENT_ATTR_PRODUCT_CODE}. Computed by identity-service from its database and rewritten
     * when a subscription changes — never edit by hand. Missing while a product code is set means nobody passes
     * (except {@link #USER_ATTR_ALL_INSTANCE_ACCESS} users).
     */
    public static final String CLIENT_ATTR_PRODUCT_CLIENT_IDS = "productClientIds";
    /**
     * Client attribute: display name of {@link #CLIENT_ATTR_PRODUCT_CODE} (e.g. {@code Collect}) shown when the user's
     * client is not subscribed to it; the code is shown when unset. Set through identity-service
     * ({@code PUT /users/instances/keycloak-client}).
     */
    public static final String CLIENT_ATTR_PRODUCT_NAME = "productName";
    /**
     * User attribute (multi-valued): the {@code data.client.client_id}s the user holds an enabled
     * {@code auth.map_principle_instance} grant for. Kept in sync by identity-service — never edit by hand.
     */
    public static final String USER_ATTR_INSTANCE_CLIENT_IDS = "instanceClientIds";
    /** User attribute: {@code "true"} when the user has {@code auth.principle.all_instance_access}. */
    public static final String USER_ATTR_ALL_INSTANCE_ACCESS = "allInstanceAccess";
    /** Execution config key (gear icon on the flow step) holding the {@link InstanceAccessMode}. */
    public static final String CONFIG_INSTANCE_ACCESS_MODE = "instanceAccessMode";

    /** Per-realm rollout switch for the instance access check, set on the flow execution's config. */
    public enum InstanceAccessMode {
        /** Check skipped; also the behaviour when the execution has no config. */
        OFF,
        /** Would-be denials are logged, the login still succeeds. */
        LOG_ONLY,
        /** Users without access to the client's instance are refused. */
        ENFORCE;

        /** Parses a config value; anything blank or unknown is {@link #OFF}. */
        public static InstanceAccessMode from(String value) {
            if (value == null || value.isBlank()) {
                return OFF;
            }
            try {
                return valueOf(value.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                return OFF;
            }
        }
    }

    // ---- Dev-only fallbacks -----------------------------------------------------------------
    private static final Logger log = Logger.getLogger(IdentityServiceConstants.class);

    private IdentityServiceConstants() {
    }

    // ---- Resolved URLs (base URL + static path) ---------------------------------------------

    /**
     * Base URL with no realm context — {@link #ENV_BASE_URL}, or {@link #DEFAULT_BASE_URL} when
     * unset/blank. Only used where no {@link RealmModel} is available yet (factory startup logging);
     * request-time resolution should use {@link #baseUrl(RealmModel)} so a realm's
     * {@link #REALM_ATTR_BASE_URL} attribute can override it.
     */
    public static String baseUrl() {
        return resolveBaseUrl(null);
    }

    /**
     * Base URL for {@code realm} — its {@link #REALM_ATTR_BASE_URL} attribute if set, else
     * {@link #ENV_BASE_URL}, else {@link #DEFAULT_BASE_URL}. Any trailing {@code '/'} is stripped so
     * callers can append a path that starts with {@code '/'}.
     */
    public static String baseUrl(RealmModel realm) {
        return resolveBaseUrl(realm);
    }

    private static String resolveBaseUrl(RealmModel realm) {
        String realmValue = realm == null ? null : realm.getAttribute(REALM_ATTR_BASE_URL);
        String envValue = System.getenv(ENV_BASE_URL);
        String value = isBlank(realmValue) ? envValue : realmValue;
        String source = !isBlank(realmValue) ? "realm attribute" : !isBlank(envValue) ? "env var" : "default";
        String base = isBlank(value) ? DEFAULT_BASE_URL : value.trim();
        base = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
        // Grep this line after setting/changing the realm attribute to confirm which source won.
        log.infof("Base URL resolved for realm %s: %s (source=%s, realmAttr=%s, env=%s)",
                realm == null ? "n/a" : realm.getName(), base, source, realmValue, envValue);
        return base;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    /**
     * Full reset-password mail callback URL with no realm context. Prefer
     * {@link #resetMailUrl(RealmModel)} at request time.
     */
    public static String resetMailUrl() {
        return baseUrl() + RESET_MAIL_PATH;
    }

    /** Full reset-password mail callback URL: {@link #baseUrl(RealmModel)} + {@link #RESET_MAIL_PATH}. */
    public static String resetMailUrl(RealmModel realm) {
        return baseUrl(realm) + RESET_MAIL_PATH;
    }

    /**
     * Full setup-password mail callback URL with no realm context. Prefer
     * {@link #setupMailUrl(RealmModel)} at request time.
     */
    public static String setupMailUrl() {
        return baseUrl() + SETUP_MAIL_PATH;
    }

    /** Full setup-password mail callback URL: {@link #baseUrl(RealmModel)} + {@link #SETUP_MAIL_PATH}. */
    public static String setupMailUrl(RealmModel realm) {
        return baseUrl(realm) + SETUP_MAIL_PATH;
    }

    /**
     * Full post-setup redirect forwarder URL with no realm context. Prefer
     * {@link #postSetupRedirectUrl(RealmModel)} at request time.
     */
    public static String postSetupRedirectUrl() {
        return baseUrl() + POST_SETUP_REDIRECT_PATH;
    }

    /**
     * Full post-setup redirect forwarder URL: {@link #baseUrl(RealmModel)} +
     * {@link #POST_SETUP_REDIRECT_PATH}.
     */
    public static String postSetupRedirectUrl(RealmModel realm) {
        return baseUrl(realm) + POST_SETUP_REDIRECT_PATH;
    }

    /**
     * Post-setup/reset landing URL handed to the action token:
     * {@link #postSetupRedirectUrl(RealmModel)} + {@code ?uid=<userId>} and, when known,
     * {@code &cid=<clientId>} — the Keycloak client the user started from. identity-service resolves
     * that client's <b>Home URL</b> and 302-redirects there, so the user lands back on the site they
     * came from (e.g. {@code stage.tenant.equabli.io}); without a {@code cid} it falls back to the
     * user's instance URL. Every destination decision lives in identity-service — this SPI only
     * reports where the user came from.
     *
     * @param clientId the authenticating client's {@code clientId}; {@code null}/blank when there is
     *                 no authentication session (e.g. admin-triggered emails), in which case it is omitted
     */
    public static String postSetupRedirectUrl(RealmModel realm, String userId, String clientId) {
        String base = postSetupRedirectUrl(realm);
        StringBuilder url = new StringBuilder(base)
                .append(base.contains("?") ? '&' : '?')
                .append(POST_SETUP_REDIRECT_PARAM_UID).append('=').append(encode(userId));
        if (!isBlank(clientId)) {
            url.append('&').append(POST_SETUP_REDIRECT_PARAM_CID).append('=').append(encode(clientId));
        }
        return url.toString();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /** {@code client}'s {@code clientId}, or {@code null} when there is no client. */
    public static String clientIdOf(ClientModel client) {
        return client == null ? null : client.getClientId();
    }
}
