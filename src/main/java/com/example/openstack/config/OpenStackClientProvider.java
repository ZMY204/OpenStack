package com.example.openstack.config;

import org.openstack4j.api.OSClient;
import org.openstack4j.openstack.OSFactory;
import org.openstack4j.model.identity.v3.Token;
import org.openstack4j.model.common.Identifier;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;
import java.util.concurrent.locks.ReentrantLock;

/**
 * OSClientV3 provider: Keystone v3 authentication with token caching & refresh.
 */
@Component
public class OpenStackClientProvider {

    private final OpenStackProperties props;
    private volatile OSClient.OSClientV3 client;
    private volatile Token token;
    private final ReentrantLock lock = new ReentrantLock();

    public OpenStackClientProvider(OpenStackProperties props) {
        this.props = props;
    }

    public OSClient.OSClientV3 getClient() {
        if (client != null && tokenValid()) return client;
        lock.lock();
        try {
            if (client != null && tokenValid()) return client;
            OSClient.OSClientV3 newClient = OSFactory.builderV3()
                    .endpoint(props.getUrl())
                    .credentials(props.getUsername(), props.getPassword(), Identifier.byName(props.getDomain()))
                    .scopeToProject(Identifier.byName(props.getProject()), Identifier.byName(props.getDomain()))
                    .authenticate();
            this.client = newClient;
            this.token = newClient.getToken();
            return client;
        } finally {
            lock.unlock();
        }
    }

    private boolean tokenValid() {
        if (token == null || token.getExpires() == null) return false;
        Date expires = token.getExpires();
        Instant expiresAt = expires.toInstant();
        // refresh margin 60s
        return Instant.now().isBefore(expiresAt.minusSeconds(60));
    }
}
