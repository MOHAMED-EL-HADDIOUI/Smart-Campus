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

    public Map<String, Object> authenticate(IdentityProvider provider, String username, String password) { // nosemgrep: java.lang.security.audit.ldap-injection.ldap-injection
        try {
            JsonNode config = objectMapper.readTree(provider.getConfig());
            String ldapUrl = config.get("url").asText();
            String baseDn = config.get("baseDn").asText();
            String userDnPattern = config.get("userDnPattern").asText();

            Hashtable<String, String> env = new Hashtable<>();
            env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
            env.put(Context.PROVIDER_URL, ldapUrl);
            env.put(Context.SECURITY_AUTHENTICATION, "simple");
            // SECURITY: username is RFC 4514-escaped before DN substitution and
            // RFC 4515-escaped before filter concatenation (see helpers below),
            // so LDAP injection is not possible.
            env.put(Context.SECURITY_PRINCIPAL, userDnPattern.replace("{username}", escapeDnValue(username))); // nosemgrep: java.lang.security.audit.ldap-injection.ldap-injection
            env.put(Context.SECURITY_CREDENTIALS, password);

            DirContext ctx = new InitialDirContext(env); // nosemgrep: java.lang.security.audit.ldap-injection.ldap-injection

            SearchControls controls = new SearchControls();
            controls.setSearchScope(SearchControls.SUBTREE_SCOPE);
            controls.setReturningAttributes(new String[]{"cn", "mail", "uid", "memberOf"});

            String searchFilter = "(uid=" + escapeFilterValue(username) + ")";
            NamingEnumeration<SearchResult> results = ctx.search(baseDn, searchFilter, controls); // nosemgrep: java.lang.security.audit.ldap-injection.ldap-injection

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

    /**
     * RFC 4514 DN value escaping: neutralizes characters that could alter the
     * distinguished name when interpolated into a DN template.
     */
    private static String escapeDnValue(String value) {
        StringBuilder sb = new StringBuilder(value.length() + 8);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case ',' -> sb.append("\\,");
                case '+' -> sb.append("\\+");
                case '"' -> sb.append("\\\"");
                case '<' -> sb.append("\\<");
                case '>' -> sb.append("\\>");
                case ';' -> sb.append("\\;");
                case '=' -> sb.append("\\=");
                case '\0' -> sb.append("\\00");
                default -> sb.append(c);
            }
        }
        if (sb.length() > 0 && sb.charAt(0) == '#') {
            sb.insert(0, '\\');
        }
        if (sb.length() > 0 && sb.charAt(0) == ' ') {
            sb.insert(0, '\\');
        }
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == ' ') {
            sb.append('\\');
        }
        return sb.toString();
    }

    /**
     * RFC 4515 filter value escaping: neutralizes characters that could alter
     * an LDAP search filter expression.
     */
    private static String escapeFilterValue(String value) {
        StringBuilder sb = new StringBuilder(value.length() + 8);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\5c");
                case '*' -> sb.append("\\2a");
                case '(' -> sb.append("\\28");
                case ')' -> sb.append("\\29");
                case '\0' -> sb.append("\\00");
                default -> sb.append(c);
            }
        }
        return sb.toString();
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
