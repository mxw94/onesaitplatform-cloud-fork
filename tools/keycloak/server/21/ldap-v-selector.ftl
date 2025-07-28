<#import "template.ftl" as layout>
<@layout.registrationLayout; section>
    <#if section = "title">
        ${msg("loginTitle",realm.name)}
    <#elseif section = "header">
        ${msg("loginTitleHtml",realm.name)}
    <#elseif section = "form">
        <form id="kc-totp-login-form" class="${properties.kcFormClass!}" action="${url.loginAction}" method="post">
            <div class="${properties.kcFormGroupClass!}">
                <div class="${properties.kcLabelWrapperClass!}">
                    <label for="vertical" class="${properties.kcLabelClass!}">Choose onesait Platform vertical</label>
                </div>

                <div class="${properties.kcInputWrapperClass!}">
                    <select id="vertical" class="${properties.kcInputClass!}" name="vertical">
                    <#list verticals as vertical>
                      <option value="${vertical}">${vertical}</option>
                    </#list>
                    </select>
                </div>
            </div>
            <div class="${properties.kcFormGroupClass!}">
                <div class="${properties.kcLabelWrapperClass!}">
                    <label for="tenant" class="${properties.kcLabelClass!}">Choose onesait Platform Tenant</label>
                </div>

                <div class="${properties.kcInputWrapperClass!}">
                    <select id="tenant" class="${properties.kcInputClass!}" name="tenant">
                      <option value="">...</option>
                    </select>
                </div>
            </div>

            <div class="${properties.kcFormGroupClass!}">
                <div id="kc-form-options" class="${properties.kcFormOptionsClass!}">
                    <div class="${properties.kcFormOptionsWrapperClass!}">
                    </div>
                </div>

                <div id="kc-form-buttons" class="${properties.kcFormButtonsClass!}">
                    <div class="${properties.kcFormButtonsWrapperClass!}">
                        <input class="${properties.kcButtonClass!} ${properties.kcButtonPrimaryClass!} ${properties.kcButtonBlockClass!} ${properties.kcButtonLargeClass!}"
                              id="kc-login" type="submit" value="${msg("doLogIn")}"/>
                    </div>
                </div>
            </div>
        </form>
        <script
          src="https://code.jquery.com/jquery-3.6.3.min.js"
          integrity="sha256-pvPw+upLPUjgMXY0G+8O0xUf+/Im1MZjXxxgOcBQBXU="
          crossorigin="anonymous"></script>
        <script>
          var tenantMap = {}
          <#list tenantMap as v, t>
              tenantMap["${v}"] = []
              <#list t as tenant>
                tenantMap["${v}"].push("${tenant}")
              </#list>
          </#list>

            $('#vertical').on('change', function(){
                loadTenants();
            })

            var loadTenants = () =>{
              $('#tenant')
                .find('option')
                .remove()
                .end()
                $.each(tenantMap[$('#vertical').val()], function(key, value) {
                       $('#tenant')
                           .append($(`<option></option>`)
                                      .attr("value", value)
                                      .text(value));
                });
            }
            $('#vertical').val('onesaitplatform').change();
            loadTenants();

        </script>
    </#if>
</@layout.registrationLayout>
