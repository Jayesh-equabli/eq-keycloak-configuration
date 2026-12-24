<#import "template.ftl" as layout>
<@layout.registrationLayout displayMessage=false; section>
    <#if section = "header">
        <div class="equabli-brand-top">EQUABLI</div>
    <#elseif section = "form">
        <div class="equabli-card">
            <h2 class="equabli-card-title">${kcSanitize(msg("errorTitle"))?no_esc}</h2>

            <div id="kc-error-message">
                <p class="equabli-info-text">${kcSanitize(message.summary)?no_esc}</p>
                <#if traceId??>
                    <p class="equabli-info-text" id="traceId">${msg("traceIdSupportMessage", traceId)}</p>
                </#if>
                <#if skipLink??>
                <#else>
                    <#if client?? && client.baseUrl?has_content>
                        <a id="backToApplication" href="${client.baseUrl}" class="equabli-btn-link">${kcSanitize(msg("backToApplication"))?no_esc}</a>
                    </#if>
                </#if>
            </div>
        </div>

        <div class="equabli-brand-bottom">
            <img src="${url.resourcesPath}/img/equabli-logo.png" alt="Equabli" class="equabli-logo-img" />
        </div>
    </#if>
</@layout.registrationLayout>
