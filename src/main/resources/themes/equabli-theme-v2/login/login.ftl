<#import "template.ftl" as layout>
<@layout.registrationLayout displayInfo=social.displayInfo; section>
    <#if section = "header">
        <div class="equabli-brand-top">EQUABLI</div>
    <#elseif section = "form">
        <div class="equabli-card">
            <h2 class="equabli-card-title">${msg("loginAccountTitle")}</h2>

            <#if realm.password>
                <form id="kc-form-login" onsubmit="login.disabled = true; return true;" action="${url.loginAction}" method="post">
                    <div class="equabli-form-group">
                        <input tabindex="1"
                               id="username"
                               class="equabli-input"
                               name="username"
                               value="${(login.username!'')}"
                               type="text"
                               autofocus
                               autocomplete="off"
                               placeholder="<#if !realm.loginWithEmailAllowed>${msg("username")}<#elseif !realm.registrationEmailAsUsername>${msg("usernameOrEmail")}<#else>${msg("email")}</#if>"
                               aria-invalid="<#if messagesPerField.existsError('username','password')>true</#if>"
                        />
                    </div>

                    <div class="equabli-form-group">
                        <input tabindex="2"
                               id="password"
                               class="equabli-input"
                               name="password"
                               type="password"
                               autocomplete="off"
                               placeholder="${msg("password")}"
                               aria-invalid="<#if messagesPerField.existsError('username','password')>true</#if>"
                        />
                    </div>

                    <div class="equabli-form-options">
                        <#if realm.rememberMe && !usernameEditDisabled??>
                            <label class="equabli-checkbox">
                                <input tabindex="3" id="rememberMe" name="rememberMe" type="checkbox" <#if login.rememberMe??>checked</#if>>
                                ${msg("rememberMe")}
                            </label>
                        </#if>

                        <#if realm.resetPasswordAllowed>
                            <span class="equabli-forgot">
                                <a tabindex="5" href="${url.loginResetCredentialsUrl}">${msg("doForgotPassword")}</a>
                            </span>
                        </#if>
                    </div>

                    <#if realm.password && recaptchaRequired?? && recaptchaRequired>
                        <div class="equabli-recaptcha-wrapper">
                            <div class="g-recaptcha" data-size="compact" data-sitekey="${recaptchaSiteKey}"></div>
                        </div>
                    </#if>

                    <input type="hidden" id="id-hidden-input" name="credentialId" <#if auth?has_content && auth.selectedCredential?has_content>value="${auth.selectedCredential}"</#if>/>

                    <div class="equabli-form-buttons">
                        <input tabindex="4"
                               class="equabli-btn-login"
                               name="login"
                               id="kc-login"
                               type="submit"
                               value="${msg("doLogIn")}"/>
                    </div>
                </form>
            </#if>

            <#if realm.password && social.providers??>
                <div class="equabli-social">
                    <ul>
                        <#list social.providers as p>
                            <li><a href="${p.loginUrl}" class="equabli-social-link">${p.displayName}</a></li>
                        </#list>
                    </ul>
                </div>
            </#if>
        </div>

        <div class="equabli-brand-bottom">
            <img src="${url.resourcesPath}/img/equabli-logo.png" alt="Equabli" class="equabli-logo-img" />
        </div>

        <#-- Goes back to the site when the page was left open too long, see the script. -->
        <script src="${url.resourcesPath}/js/idle-restart.js" data-home-url="${(client.baseUrl)!''}" defer></script>

    <#elseif section = "info">
        <#if realm.password && realm.registrationAllowed && !registrationDisabled??>
            <div id="kc-registration">
                <span>${msg("noAccount")} <a tabindex="6" href="${url.registrationUrl}">${msg("doRegister")}</a></span>
            </div>
        </#if>
    </#if>
</@layout.registrationLayout>
