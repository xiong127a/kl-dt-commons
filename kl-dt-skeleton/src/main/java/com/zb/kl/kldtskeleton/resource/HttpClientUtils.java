package com.zb.kl.kldtskeleton.resource;

//import org.w3c.dom.Document;

import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtskeleton.resource.utils.HttpUtilities;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@KLResources(name = "HttpClient", description = "Http client services")
public class HttpClientUtils extends ResourceModel {

    private static final Logger LOG = LoggerFactory.getLogger(HttpClientUtils.class);

    @KLServiceDefinition(code = "getCookies", name = "getCookies", description = "Issue a URL call and get the returned cookies back")
    @KLServiceResult(code = "result", name = "result", description = "Cookies", dataType = "STRING")
    public String getCookies(
            @KLServiceParameter(code = "url", name = "url", description = "URL to load", dataType = "STRING") final String url,
            @KLServiceParameter(code = "username", name = "username", description = "Optional user name credential", dataType = "STRING") final String username,
            @KLServiceParameter(code = "password", name = "password", description = "Optional password credential", dataType = "STRING") final String password,
            @KLServiceParameter(code = "headers", name = "headers", description = "Optional HTTP headers", dataType = "JSON") final JSONObject headers,
            @KLServiceParameter(code = "ignoreSSLErrors", name = "ignoreSSLErrors", description = "Ignore SSL Certificate Errors", dataType = "BOOLEAN") final Boolean ignoreSSLErrors,
            @KLServiceParameter(code = "timeout", name = "timeout", description = "Optional timeout in seconds", dataType = "DOUBLE", extraInfos = {"defaultValue:60"}) final Double timeout,
            @KLServiceParameter(code = "useNTLM", name = "useNTLM", description = "Use NTLM Authentication", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useNTLM,
            @KLServiceParameter(code = "workstation", name = "workstation", description = "Auth workstation", dataType = "STRING", extraInfos = {"defaultValue:"}) final String workstation,
            @KLServiceParameter(code = "domain", name = "domain", description = "Auth domain", dataType = "STRING", extraInfos = {"defaultValue:"}) final String domain,
            @KLServiceParameter(code = "useProxy", name = "useProxy", description = "Use Proxy server", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useProxy,
            @KLServiceParameter(code = "proxyHost", name = "proxyHost", description = "Proxy host", dataType = "STRING", extraInfos = {"defaultValue:"}) final String proxyHost,
            @KLServiceParameter(code = "proxyPort", name = "proxyPort", description = "Proxy port", dataType = "INT", extraInfos = {"defaultValue:8080"}) final Integer proxyPort,
            @KLServiceParameter(code = "proxyScheme", name = "proxyScheme", description = "Proxy scheme", dataType = "STRING", extraInfos = {"defaultValue:http"}) final String proxyScheme
    ) throws Exception {
        return HttpUtilities.getCookies(url, username, password, headers, ignoreSSLErrors, timeout, useNTLM, workstation, domain, useProxy, proxyHost, proxyPort, proxyScheme);
    }

    @KLServiceDefinition(code = "delete", name = "delete", description = "Invoke an HTTP delete request on a URL")
    public void delete(
            @KLServiceParameter(code = "url", name = "url", description = "URL to load", dataType = "STRING") final String url,
            @KLServiceParameter(code = "username", name = "username", description = "Optional user name credential", dataType = "STRING") final String username,
            @KLServiceParameter(code = "password", name = "password", description = "Optional password credential", dataType = "STRING") final String password,
            @KLServiceParameter(code = "headers", name = "headers", description = "Optional HTTP headers", dataType = "JSON") final JSONObject headers,
            @KLServiceParameter(code = "ignoreSSLErrors", name = "ignoreSSLErrors", description = "Ignore SSL Certificate Errors", dataType = "BOOLEAN") final Boolean ignoreSSLErrors,
            @KLServiceParameter(code = "withCookies", name = "withCookies", description = "Include cookies in response", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean withCookies,
            @KLServiceParameter(code = "timeout", name = "timeout", description = "Optional timeout in seconds", dataType = "DOUBLE", extraInfos = {"defaultValue:60"}) final Double timeout,
            @KLServiceParameter(code = "useNTLM", name = "useNTLM", description = "Use NTLM Authentication", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useNTLM,
            @KLServiceParameter(code = "workstation", name = "workstation", description = "Auth workstation", dataType = "STRING", extraInfos = {"defaultValue:"}) final String workstation,
            @KLServiceParameter(code = "domain", name = "domain", description = "Auth domain", dataType = "STRING", extraInfos = {"defaultValue:"}) final String domain,
            @KLServiceParameter(code = "useProxy", name = "useProxy", description = "Use Proxy server", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useProxy,
            @KLServiceParameter(code = "proxyHost", name = "proxyHost", description = "Proxy host", dataType = "STRING", extraInfos = {"defaultValue:"}) final String proxyHost,
            @KLServiceParameter(code = "proxyPort", name = "proxyPort", description = "Proxy port", dataType = "INT", extraInfos = {"defaultValue:8080"}) final Integer proxyPort,
            @KLServiceParameter(code = "proxyScheme", name = "proxyScheme", description = "Proxy scheme", dataType = "STRING", extraInfos = {"defaultValue:http"}) final String proxyScheme
    ) throws Exception {
        HttpUtilities.delete(url, username, password, headers, ignoreSSLErrors, withCookies, timeout, useNTLM, workstation, domain, useProxy, proxyHost, proxyPort, proxyScheme);
    }

    @KLServiceDefinition(code = "getText", name = "getText", description = "Get text content from a URL")
    @KLServiceResult(code = "result", name = "result", description = "Loaded content as text content", dataType = "STRING")
    public String getText(@KLServiceParameter(code = "url", name = "url", description = "URL to load", dataType = "STRING") final String url,
                          @KLServiceParameter(code = "username", name = "username", description = "Optional user name credential", dataType = "STRING") final String username,
                          @KLServiceParameter(code = "password", name = "password", description = "Optional password credential", dataType = "STRING") final String password,
                          @KLServiceParameter(code = "headers", name = "headers", description = "Optional HTTP headers", dataType = "JSON") final JSONObject headers,
                          @KLServiceParameter(code = "ignoreSSLErrors", name = "ignoreSSLErrors", description = "Ignore SSL Certificate Errors", dataType = "BOOLEAN") final Boolean ignoreSSLErrors,
                          @KLServiceParameter(code = "withCookies", name = "withCookies", description = "Include cookies in response", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean withCookies,
                          @KLServiceParameter(code = "timeout", name = "timeout", description = "Optional timeout in seconds", dataType = "DOUBLE", extraInfos = {"defaultValue:60"}) final Double timeout,
                          @KLServiceParameter(code = "useNTLM", name = "useNTLM", description = "Use NTLM Authentication", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useNTLM,
                          @KLServiceParameter(code = "workstation", name = "workstation", description = "Auth workstation", dataType = "STRING", extraInfos = {"defaultValue:"}) final String workstation,
                          @KLServiceParameter(code = "domain", name = "domain", description = "Auth domain", dataType = "STRING", extraInfos = {"defaultValue:"}) final String domain,
                          @KLServiceParameter(code = "useProxy", name = "useProxy", description = "Use Proxy server", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useProxy,
                          @KLServiceParameter(code = "proxyHost", name = "proxyHost", description = "Proxy host", dataType = "STRING", extraInfos = {"defaultValue:"}) final String proxyHost,
                          @KLServiceParameter(code = "proxyPort", name = "proxyPort", description = "Proxy port", dataType = "INT", extraInfos = {"defaultValue:8080"}) final Integer proxyPort,
                          @KLServiceParameter(code = "proxyScheme", name = "proxyScheme", description = "Proxy scheme", dataType = "STRING", extraInfos = {"defaultValue:http"}) final String proxyScheme,
                          @KLServiceParameter(code = "appendHeader", name = "appendHeader", description = "Append header in response; optional: default value is true", dataType = "BOOLEAN", extraInfos = {"defaultValue:true"}) final Boolean appendHeader
    ) throws Exception {
        return HttpUtilities.loadText(url, username, password, headers, ignoreSSLErrors, withCookies, timeout, useNTLM, workstation, domain, useProxy, proxyHost, proxyPort, proxyScheme, appendHeader);
    }

    @KLServiceDefinition(code = "getJSON", name = "getJSON", description = "Get json content from a URL")
    @KLServiceResult(code = "result", name = "result", description = "Loaded content as text content", dataType = "JSON")
    public JSONObject getJSON(@KLServiceParameter(code = "url", name = "url", description = "URL to load", dataType = "STRING") final String url,
                              @KLServiceParameter(code = "username", name = "username", description = "Optional user name credential", dataType = "STRING") final String username,
                              @KLServiceParameter(code = "password", name = "password", description = "Optional password credential", dataType = "STRING") final String password,
                              @KLServiceParameter(code = "headers", name = "headers", description = "Optional HTTP headers", dataType = "JSON") final JSONObject headers,
                              @KLServiceParameter(code = "ignoreSSLErrors", name = "ignoreSSLErrors", description = "Ignore SSL Certificate Errors", dataType = "BOOLEAN") final Boolean ignoreSSLErrors,
                              @KLServiceParameter(code = "withCookies", name = "withCookies", description = "Include cookies in response", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean withCookies,
                              @KLServiceParameter(code = "timeout", name = "timeout", description = "Optional timeout in seconds", dataType = "DOUBLE", extraInfos = {"defaultValue:60"}) final Double timeout,
                              @KLServiceParameter(code = "useNTLM", name = "useNTLM", description = "Use NTLM Authentication", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useNTLM,
                              @KLServiceParameter(code = "workstation", name = "workstation", description = "Auth workstation", dataType = "STRING", extraInfos = {"defaultValue:"}) final String workstation,
                              @KLServiceParameter(code = "domain", name = "domain", description = "Auth domain", dataType = "STRING", extraInfos = {"defaultValue:"}) final String domain,
                              @KLServiceParameter(code = "useProxy", name = "useProxy", description = "Use Proxy server", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useProxy,
                              @KLServiceParameter(code = "proxyHost", name = "proxyHost", description = "Proxy host", dataType = "STRING", extraInfos = {"defaultValue:"}) final String proxyHost,
                              @KLServiceParameter(code = "proxyPort", name = "proxyPort", description = "Proxy port", dataType = "INT", extraInfos = {"defaultValue:8080"}) final Integer proxyPort,
                              @KLServiceParameter(code = "proxyScheme", name = "proxyScheme", description = "Proxy scheme", dataType = "STRING", extraInfos = {"defaultValue:http"}) final String proxyScheme
    ) throws Exception {
        return HttpUtilities.loadJSON(url, username, password, headers, ignoreSSLErrors, withCookies, timeout, useNTLM, workstation, domain, useProxy, proxyHost, proxyPort, proxyScheme);
    }

    @KLServiceDefinition(code = "postText", name = "postText", description = "Load text content from a URL via HTTP POST")
    @KLServiceResult(code = "result", name = "result", description = "Loaded content as string", dataType = "STRING")
    public String postText(
            @KLServiceParameter(code = "url", name = "url", description = "URL to load", dataType = "STRING") final String url,
            @KLServiceParameter(code = "content", name = "content", description = "Posted content as string", dataType = "STRING") final String content,
            @KLServiceParameter(code = "contentType", name = "contentType", description = "Posted content type as string", dataType = "STRING") final String contentType,
            @KLServiceParameter(code = "username", name = "username", description = "Optional user name credential", dataType = "STRING") final String username,
            @KLServiceParameter(code = "password", name = "password", description = "Optional password credential", dataType = "STRING") final String password,
            @KLServiceParameter(code = "headers", name = "headers", description = "Optional HTTP headers", dataType = "JSON") final JSONObject headers,
            @KLServiceParameter(code = "ignoreSSLErrors", name = "ignoreSSLErrors", description = "Ignore SSL Certificate Errors", dataType = "BOOLEAN") final Boolean ignoreSSLErrors,
            @KLServiceParameter(code = "withCookies", name = "withCookies", description = "Include cookies in response", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean withCookies,
            @KLServiceParameter(code = "timeout", name = "timeout", description = "Optional timeout in seconds", dataType = "DOUBLE", extraInfos = {"defaultValue:60"}) final Double timeout,
            @KLServiceParameter(code = "useNTLM", name = "useNTLM", description = "Use NTLM Authentication", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useNTLM,
            @KLServiceParameter(code = "workstation", name = "workstation", description = "Auth workstation", dataType = "STRING", extraInfos = {"defaultValue:"}) final String workstation,
            @KLServiceParameter(code = "domain", name = "domain", description = "Auth domain", dataType = "STRING", extraInfos = {"defaultValue:"}) final String domain,
            @KLServiceParameter(code = "useProxy", name = "useProxy", description = "Use Proxy server", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useProxy,
            @KLServiceParameter(code = "proxyHost", name = "proxyHost", description = "Proxy host", dataType = "STRING", extraInfos = {"defaultValue:"}) final String proxyHost,
            @KLServiceParameter(code = "proxyPort", name = "proxyPort", description = "Proxy port", dataType = "INT", extraInfos = {"defaultValue:8080"}) final Integer proxyPort,
            @KLServiceParameter(code = "proxyScheme", name = "proxyScheme", description = "Proxy scheme", dataType = "STRING", extraInfos = {"defaultValue:http"}) final String proxyScheme
    ) throws Exception {
        return HttpUtilities.postText(url, content, contentType, username, password, headers, ignoreSSLErrors, withCookies, timeout, useNTLM, workstation, domain, useProxy, proxyHost, proxyPort, proxyScheme);
    }

    @KLServiceDefinition(code = "postJSON", name = "postJSON", description = "Load JSON content from a URL via HTTP POST")
    @KLServiceResult(code = "result", name = "result", description = "Loaded content as JSON Object", dataType = "JSON")
    public JSONObject postJSON(
            @KLServiceParameter(code = "url", name = "url", description = "URL to load", dataType = "STRING") final String url,
            @KLServiceParameter(code = "content", name = "content", description = "Posted content as JSON object", dataType = "JSON") final JSONObject content,
            @KLServiceParameter(code = "username", name = "username", description = "Optional user name credential", dataType = "STRING") final String username,
            @KLServiceParameter(code = "password", name = "password", description = "Optional password credential", dataType = "STRING") final String password,
            @KLServiceParameter(code = "headers", name = "headers", description = "Optional HTTP headers", dataType = "JSON") final JSONObject headers,
            @KLServiceParameter(code = "ignoreSSLErrors", name = "ignoreSSLErrors", description = "Ignore SSL Certificate Errors", dataType = "BOOLEAN") final Boolean ignoreSSLErrors,
            @KLServiceParameter(code = "withCookies", name = "withCookies", description = "Include cookies in response", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean withCookies,
            @KLServiceParameter(code = "timeout", name = "timeout", description = "Optional timeout in seconds", dataType = "DOUBLE", extraInfos = {"defaultValue:60"}) final Double timeout,
            @KLServiceParameter(code = "useNTLM", name = "useNTLM", description = "Use NTLM Authentication", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useNTLM,
            @KLServiceParameter(code = "workstation", name = "workstation", description = "Auth workstation", dataType = "STRING", extraInfos = {"defaultValue:"}) final String workstation,
            @KLServiceParameter(code = "domain", name = "domain", description = "Auth domain", dataType = "STRING", extraInfos = {"defaultValue:"}) final String domain,
            @KLServiceParameter(code = "useProxy", name = "useProxy", description = "Use Proxy server", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useProxy,
            @KLServiceParameter(code = "proxyHost", name = "proxyHost", description = "Proxy host", dataType = "STRING", extraInfos = {"defaultValue:"}) final String proxyHost,
            @KLServiceParameter(code = "proxyPort", name = "proxyPort", description = "Proxy port", dataType = "INT", extraInfos = {"defaultValue:8080"}) final Integer proxyPort,
            @KLServiceParameter(code = "proxyScheme", name = "proxyScheme", description = "Proxy scheme", dataType = "STRING", extraInfos = {"defaultValue:http"}) final String proxyScheme
    ) throws Exception {
        return HttpUtilities.postJSON(url, content, username, password, headers, ignoreSSLErrors, withCookies, timeout, useNTLM, workstation, domain, useProxy, proxyHost, proxyPort, proxyScheme);
    }

    @KLServiceDefinition(code = "putJSON", name = "putJSON", description = "Load JSON content from a URL via HTTP PUT")
    @KLServiceResult(code = "result", name = "result", description = "Loaded content as JSON Object", dataType = "JSON")
    public JSONObject putJSON(
            @KLServiceParameter(code = "url", name = "url", description = "URL to load", dataType = "STRING") final String url,
            @KLServiceParameter(code = "content", name = "content", description = "Posted content as JSON object", dataType = "JSON") final JSONObject content,
            @KLServiceParameter(code = "username", name = "username", description = "Optional user name credential", dataType = "STRING") final String username,
            @KLServiceParameter(code = "password", name = "password", description = "Optional password credential", dataType = "STRING") final String password,
            @KLServiceParameter(code = "headers", name = "headers", description = "Optional HTTP headers", dataType = "JSON") final JSONObject headers,
            @KLServiceParameter(code = "ignoreSSLErrors", name = "ignoreSSLErrors", description = "Ignore SSL Certificate Errors", dataType = "BOOLEAN") final Boolean ignoreSSLErrors,
            @KLServiceParameter(code = "withCookies", name = "withCookies", description = "Include cookies in response", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean withCookies,
            @KLServiceParameter(code = "timeout", name = "timeout", description = "Optional timeout in seconds", dataType = "DOUBLE", extraInfos = {"defaultValue:60"}) final Double timeout,
            @KLServiceParameter(code = "useNTLM", name = "useNTLM", description = "Use NTLM Authentication", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useNTLM,
            @KLServiceParameter(code = "workstation", name = "workstation", description = "Auth workstation", dataType = "STRING", extraInfos = {"defaultValue:"}) final String workstation,
            @KLServiceParameter(code = "domain", name = "domain", description = "Auth domain", dataType = "STRING", extraInfos = {"defaultValue:"}) final String domain,
            @KLServiceParameter(code = "useProxy", name = "useProxy", description = "Use Proxy server", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useProxy,
            @KLServiceParameter(code = "proxyHost", name = "proxyHost", description = "Proxy host", dataType = "STRING", extraInfos = {"defaultValue:"}) final String proxyHost,
            @KLServiceParameter(code = "proxyPort", name = "proxyPort", description = "Proxy port", dataType = "INT", extraInfos = {"defaultValue:8080"}) final Integer proxyPort,
            @KLServiceParameter(code = "proxyScheme", name = "proxyScheme", description = "Proxy scheme", dataType = "STRING", extraInfos = {"defaultValue:http"}) final String proxyScheme
    ) throws Exception {
        return HttpUtilities.putJSON(url, content, username, password, headers, ignoreSSLErrors, withCookies, timeout, useNTLM, workstation, domain, useProxy, proxyHost, proxyPort, proxyScheme);
    }

    @KLServiceDefinition(code = "putText", name = "putText", description = "Load text content from a URL via HTTP PUT")
    @KLServiceResult(code = "result", name = "result", description = "Loaded content as a string", dataType = "STRING")
    public String putText(
            @KLServiceParameter(code = "url", name = "url", description = "URL to load", dataType = "STRING") final String url,
            @KLServiceParameter(code = "content", name = "content", description = "Posted content as string", dataType = "STRING") final String content,
            @KLServiceParameter(code = "contentType", name = "contentType", description = "Posted content type as string", dataType = "STRING") final String contentType,
            @KLServiceParameter(code = "username", name = "username", description = "Optional user name credential", dataType = "STRING") final String username,
            @KLServiceParameter(code = "password", name = "password", description = "Optional password credential", dataType = "STRING") final String password,
            @KLServiceParameter(code = "headers", name = "headers", description = "Optional HTTP headers", dataType = "JSON") final JSONObject headers,
            @KLServiceParameter(code = "ignoreSSLErrors", name = "ignoreSSLErrors", description = "Ignore SSL Certificate Errors", dataType = "BOOLEAN") final Boolean ignoreSSLErrors,
            @KLServiceParameter(code = "withCookies", name = "withCookies", description = "Include cookies in response", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean withCookies,
            @KLServiceParameter(code = "timeout", name = "timeout", description = "Optional timeout in seconds", dataType = "DOUBLE", extraInfos = {"defaultValue:60"}) final Double timeout,
            @KLServiceParameter(code = "useNTLM", name = "useNTLM", description = "Use NTLM Authentication", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useNTLM,
            @KLServiceParameter(code = "workstation", name = "workstation", description = "Auth workstation", dataType = "STRING", extraInfos = {"defaultValue:"}) final String workstation,
            @KLServiceParameter(code = "domain", name = "domain", description = "Auth domain", dataType = "STRING", extraInfos = {"defaultValue:"}) final String domain,
            @KLServiceParameter(code = "useProxy", name = "useProxy", description = "Use Proxy server", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean useProxy,
            @KLServiceParameter(code = "proxyHost", name = "proxyHost", description = "Proxy host", dataType = "STRING", extraInfos = {"defaultValue:"}) final String proxyHost,
            @KLServiceParameter(code = "proxyPort", name = "proxyPort", description = "Proxy port", dataType = "INT", extraInfos = {"defaultValue:8080"}) final Integer proxyPort,
            @KLServiceParameter(code = "proxyScheme", name = "proxyScheme", description = "Proxy scheme", dataType = "STRING", extraInfos = {"defaultValue:http"}) final String proxyScheme
    ) throws Exception {
        return HttpUtilities.putText(url, content, contentType, username, password, headers, ignoreSSLErrors, withCookies, timeout, useNTLM, workstation, domain, useProxy, proxyHost, proxyPort, proxyScheme);
    }

}
