
package org.beingtech.cowork.server.handler;

import org.eclipse.jetty.http.HttpHeader;
import org.eclipse.jetty.util.Callback;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.Response;
import org.eclipse.jetty.io.Content;

public class HealthHandler extends Handler.Abstract.NonBlocking {

    private static final String HEALTH_PATH = "/api/health";

    @Override
    public boolean handle(
            Request request,
            Response response,
            Callback callback) {

        String path = request.getHttpURI().getPath();

        if (!HEALTH_PATH.equals(path)) {
            return false;
        }

        if (!"GET".equals(request.getMethod())) {
            response.setStatus(405);
            Content.Sink.write(
                    response, true, "{\"error\":\"Method Not Allowed\"}", callback);
            return true;
        }

        response.setStatus(200);
        response.getHeaders().put(
                HttpHeader.CONTENT_TYPE,
                "application/json; charset=UTF-8");

        Content.Sink.write(
                response,
                true,
                "{\"status\":\"UP\",\"application\":\"BeingTech Cowork\"}",
                callback);

        return true;
    }
}
