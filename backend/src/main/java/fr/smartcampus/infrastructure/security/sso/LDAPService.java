package fr.smartcampus.infrastructure.security.sso;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.smartcampus.domain.entity.IdentityProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.naming.Context;
import javax.naming.NamingEnumeration;
import javax.naming.directory.*;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;

@Service
@Slf4j
public class LDAPService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> authenticate(IdentityProvider provider, String username, String password) {
        try {
            JsonNode config = objectMapper.readTree(provider.getConfig());
            String ldapUrl = config.get("url").asText();
            String baseDn = config.get("baseDn").asText();
            String userDnPattern = config.get("userDnPattern").asText();

            Hashtable<String, String> env = new Hashtable<>();
            env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
            env.put(Context.PROVIDER_URL, ldapUrl);
            env.put(Context.SECURITY_AUTHENTICATION, "simple");
            env.put(Context.SECURITY_PRINCIPAL, userDnPattern.replace("{username}", username));
            env.put(Context.SECURITY_CREDENTIALS, password);

            DirContext ctx = new InitialDirContext(env);

            SearchControls controls = new SearchControls();
            controls.setSearchScope(SearchControls.SUBTREE_SCOPE);
            controls.setReturningAttributes(new String[]{"cn", "mail", "uid", "memberOf"});

            String searchFilter = "(uid=" + username + ")";
            NamingEnumeration<SearchResult> results = ctx.search(baseDn, searchFilter, controls);

            Map<String, Object> userInfo = new HashMap<>();
            if (results.hasMore()) {
                SearchResult result = results.next();
                Attributes attrs = result.getAttributes();

                userInfo.put("sub", getAttributeValue(attrs, "uid"));
                userInfo.put("email", getAttributeValue(attrs, "mail"));
                userInfo.put("name", getAttributeValue(attrs, "cn"));
                userInfo.put("groups", getGroupMemberships(attrs));
            }

            ctx.close();
            log.info("LDAP authentication successful for user: {}", username);
            return userInfo;
        } catch (Exception e) {
            log.error("LDAP authentication failed for user: {}", username, e);
            throw new RuntimeException("LDAP authentication failed", e);
        }
    }

    private String getAttributeValue(Attributes attrs, String name) {
        try {
            Attribute attr = attrs.get(name);
            return attr != null ? attr.get().toString() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private java.util.List<String> getGroupMemberships(Attributes attrs) {
        java.util.List<String> groups = new java.util.ArrayList<>();
        try {
            Attribute memberOf = attrs.get("memberOf");
            if (memberOf != null) {
                NamingEnumeration<?> values = memberOf.getAll();
                while (values.hasMore()) {
                    String dn = values.next().toString();
                    // Extract CN from DN
                    String cn = dn.split(",")[0].replace("CN=", "");
                    groups.add(cn);
                }
            }
        } catch (Exception e) {
            log.warn("Failed to extract group memberships", e);
        }
        return groups;
    }
}
