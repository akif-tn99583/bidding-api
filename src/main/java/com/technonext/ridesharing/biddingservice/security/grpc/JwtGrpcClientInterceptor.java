package com.technonext.ridesharing.biddingservice.security.grpc;

import com.technonext.ridesharing.biddingservice.security.util.SecurityUtils;
import io.grpc.*;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.context.SecurityContextHolder;

@Log4j2
public class JwtGrpcClientInterceptor implements ClientInterceptor {

    private static final Metadata.Key<String> AUTHORIZATION =
        Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER);

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
        MethodDescriptor<ReqT, RespT> method,
        CallOptions callOptions,
        Channel next) {

        return new ForwardingClientCall.SimpleForwardingClientCall<ReqT, RespT>(
            next.newCall(method, callOptions)) {

            @Override
            public void start(Listener<RespT> responseListener, Metadata headers) {
                // Add JWT token from security context to outgoing calls
                if (SecurityContextHolder.getContext().getAuthentication() != null) {
                    SecurityUtils.getCurrentAccessToken().ifPresent(token -> {
                        log.debug("Adding JWT token to outgoing gRPC call");
                        headers.put(AUTHORIZATION, "Bearer " + token);
                    });
                }

                super.start(responseListener, headers);
            }
        };
    }
}