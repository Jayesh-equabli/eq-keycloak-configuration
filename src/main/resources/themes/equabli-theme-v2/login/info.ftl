<#import "template.ftl" as layout>
<@layout.registrationLayout displayMessage=false; section>
    <#if section = "header">
        <div class="equabli-brand-top">EQUABLI</div>
    <#elseif section = "form">
        <div class="equabli-card">
            <#if messageHeader??>
                <h2 class="equabli-card-title">${kcSanitize(msg("${messageHeader}"))?no_esc}</h2>
            </#if>

            <div id="kc-info-message">
                <p class="equabli-info-text">
                    ${kcSanitize(message.summary)?no_esc}<#if requiredActions??><#list requiredActions>: <b><#items as reqActionItem>${kcSanitize(msg("requiredAction.${reqActionItem}"))?no_esc}<#sep>, </#items></b></#list></#if>
                </p>

                <#if skipLink??>
                <#else>
                    <#if pageRedirectUri?has_content>
                        <a href="${pageRedirectUri}" class="equabli-btn-link">${kcSanitize(msg("backToApplication"))?no_esc}</a>
                    <#elseif actionUri?has_content>
                        <a href="${actionUri}" class="equabli-btn-link">${kcSanitize(msg("proceedWithAction"))?no_esc}</a>
                    <#elseif (client.baseUrl)?has_content>
                        <a href="${client.baseUrl}" class="equabli-btn-link">${kcSanitize(msg("backToApplication"))?no_esc}</a>
                    </#if>
                </#if>
            </div>
        </div>

        <div class="equabli-brand-bottom">
            <img src="${url.resourcesPath}/img/equabli-logo.png" alt="Equabli" class="equabli-logo-img" />
        </div>
    </#if>
</@layout.registrationLayout>
