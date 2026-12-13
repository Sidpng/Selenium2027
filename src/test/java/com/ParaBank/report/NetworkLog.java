package com.ParaBank.report;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.module.Network;
import org.openqa.selenium.bidi.network.Header;
import org.openqa.selenium.bidi.network.RequestData;
import org.openqa.selenium.bidi.network.ResponseData;

/** Records every request one browser makes, using WebDriver BiDi. */
public final class NetworkLog implements AutoCloseable {

    /** status 0 means no response was received; error then says why. */
    public record Entry(String method, String url, int status, String statusText, String type, long millis,
            boolean pageRequest, Map<String, String> requestHeaders, Map<String, String> responseHeaders,
            String error) {
    }

    private final Network network;
    private final Map<String, Long> started = new ConcurrentHashMap<>();
    private final List<Entry> entries = Collections.synchronizedList(new ArrayList<>());

    public NetworkLog(WebDriver driver) {
        network = new Network(driver);
        network.onBeforeRequestSent(
                event -> started.put(event.getRequest().getRequestId(), event.getTimestamp()));
        network.onResponseCompleted(event -> {
            RequestData request = event.getRequest();
            ResponseData response = event.getResponseData();
            entries.add(new Entry(request.getMethod(), request.getUrl(), response.getStatus(),
                    response.getStatusText(), response.getMimeType(),
                    elapsed(request.getRequestId(), event.getTimestamp()), event.getNavigationId() != null,
                    headers(request.getHeaders()), headers(response.getHeaders()), ""));
        });
        network.onFetchError(event -> {
            RequestData request = event.getRequest();
            entries.add(new Entry(request.getMethod(), request.getUrl(), 0, "", "",
                    elapsed(request.getRequestId(), event.getTimestamp()), event.getNavigationId() != null,
                    headers(request.getHeaders()), Map.of(), event.getErrorText()));
        });
    }

    public List<Entry> entries() {
        synchronized (entries) {
            return new ArrayList<>(entries);
        }
    }

    private long elapsed(String requestId, long end) {
        Long start = started.get(requestId);
        return start == null ? 0 : end - start;
    }

    /** Secrets are masked, because the report is shared outside the team. */
    private static Map<String, String> headers(List<Header> headers) {
        Map<String, String> result = new LinkedHashMap<>();
        for (Header header : headers) {
            String name = header.getName().toLowerCase();
            boolean secret = name.contains("cookie") || name.contains("authorization")
                    || name.contains("token") || name.contains("api-key");
            result.put(header.getName(), secret ? "***hidden***" : header.getValue().getValue());
        }
        return result;
    }

    @Override
    public void close() {
        network.close();
    }
}
