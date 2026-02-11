package org.sigmaplex.journeytogether.networking;

import java.util.ArrayList;

public final class HttpResponse {
    private final int statusCode;
    private final byte[] body;
    private final ArrayList<HttpHeader> headers = new ArrayList<>();

    public HttpResponse(int statusCode, byte[] body, ArrayList<HttpHeader> headers) {
        this(statusCode, body);
        for (HttpHeader header : headers) {
            addHeader(header.name(), header.value());
        }
    }

    public HttpResponse(int statusCode) {
        this(statusCode, null);
    }

    public HttpResponse(int statusCode, byte[] body) {
        this.statusCode = statusCode;
        this.body = body;
    }

    public int getStatusCode() {
        return statusCode;
    }


    public byte[] getBody() {
        return body;
    }

    public boolean hasBody() {
        return body != null;
    }

    public HttpResponse addHeader(String name, String value) {
        headers.add(new HttpHeader(name, value));
        return this;
    }

    public ArrayList<HttpHeader> getHeaders() {
        return headers;
    }

    public boolean hasHeaders() {
        return !this.headers.isEmpty();
    }


}
