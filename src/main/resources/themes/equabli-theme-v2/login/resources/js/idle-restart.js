/*
 * Restarts a login that was left open too long by sending the browser back to the site it came from.
 *
 * Keycloak restarts a timed-out login with the ORIGINAL OAuth "state", which Cloudflare Access and
 * identity-service may already have expired ("Invalid session"). Going back to the site gets a new one.
 *
 * Where to go: the origin of redirect_uri (works for every site, nothing to configure). Behind Cloudflare
 * Access redirect_uri is Cloudflare's own callback, so the Keycloak client's Home URL is used instead;
 * without one the page is left alone.
 */
(function () {
    "use strict";

    var MAX_AGE_MS = 25 * 60 * 1000;   // keep below the realm's Login timeout
    var CHECK_EVERY_MS = 30 * 1000;
    var TYPING_GRACE_MS = 60 * 1000;   // don't wipe the form while the user is typing
    var KEY = "equabliLoginStart";

    var homeUrl = document.currentScript.getAttribute("data-home-url");
    var lastInputAt = 0;

    function httpUrl(value) {
        try {
            var url = new URL(value);
            return url.protocol === "https:" || url.protocol === "http:" ? url : null;
        } catch (e) {
            return null;
        }
    }

    function read() {
        try {
            return JSON.parse(sessionStorage.getItem(KEY));
        } catch (e) {
            return null;
        }
    }

    function write(value) {
        try {
            if (value) {
                sessionStorage.setItem(KEY, JSON.stringify(value));
            } else {
                sessionStorage.removeItem(KEY);
            }
        } catch (e) {
            // storage unavailable: only this page's own age is used
        }
    }

    var start = read();
    // Only on this path has Keycloak validated redirect_uri; elsewhere a query parameter could be forged.
    if (/\/protocol\/openid-connect\/auth$/.test(location.pathname)) {
        var params = new URLSearchParams(location.search);
        var state = params.get("state");
        // A reload keeps the same state, and so the same age.
        if (!start || !state || start.state !== state) {
            var site = httpUrl(params.get("redirect_uri"));
            var viaCloudflare = site && /\.cloudflareaccess\.com$/i.test(site.hostname);
            start = { at: Date.now(), state: state, site: site && !viaCloudflare ? site.origin + "/" : null };
            write(start);
        }
    }
    // Other login pages (e.g. after a wrong password) keep the age of the login they belong to.
    start = start || { at: Date.now(), site: null };

    var home = httpUrl(homeUrl);
    var target = start.site || (home && home.href);
    if (!target) {
        return;
    }

    function restartIfOld() {
        var now = Date.now();
        if (now - start.at > MAX_AGE_MS && now - lastInputAt > TYPING_GRACE_MS) {
            write(null);   // so the next page starts fresh and can never loop
            clearInterval(timer);
            location.replace(target);
        }
    }

    document.addEventListener("input", function () {
        lastInputAt = Date.now();
    });
    document.addEventListener("visibilitychange", restartIfOld);
    var timer = setInterval(restartIfOld, CHECK_EVERY_MS);
    restartIfOld();
})();
