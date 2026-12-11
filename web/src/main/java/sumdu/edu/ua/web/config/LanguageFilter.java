package sumdu.edu.ua.web.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Set;

@Component
public class LanguageFilter extends OncePerRequestFilter {

    private static final String NAME = "lang";
    private static final Set<String> SUPPORTED = Set.of("uk", "en");

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws ServletException, IOException {
        String lang = req.getParameter(NAME);
        if (lang != null && SUPPORTED.contains(lang)) {
            Cookie cookie = new Cookie(NAME, lang);
            cookie.setPath("/");
            cookie.setMaxAge(60 * 60 * 24 * 30);
            resp.addCookie(cookie);
        } else {
            lang = fromCookie(req);
        }
        if (lang == null && req.getHeader("Accept-Language") == null) {
            lang = "uk";
        }

        if (lang == null) {
            chain.doFilter(req, resp);
            return;
        }
        Locale locale = Locale.forLanguageTag(lang);
        chain.doFilter(new HttpServletRequestWrapper(req) {
            @Override
            public Locale getLocale() {
                return locale;
            }

            @Override
            public Enumeration<Locale> getLocales() {
                return Collections.enumeration(Set.of(locale));
            }
        }, resp);
    }

    private String fromCookie(HttpServletRequest req) {
        if (req.getCookies() == null) {
            return null;
        }
        for (Cookie c : req.getCookies()) {
            if (NAME.equals(c.getName()) && SUPPORTED.contains(c.getValue())) {
                return c.getValue();
            }
        }
        return null;
    }
}
