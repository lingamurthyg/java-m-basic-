// =============================================================================
// RULE ID   : cr-java-0107
// RULE NAME : WAR Packaging
// CATEGORY  : LegacyFramework
// DESCRIPTION: Application is packaged as a WAR (Web Application Archive) file
//              which assumes deployment to an external application server. Cloud
//              environments prefer executable JAR files with embedded servers for
//              better container compatibility and simplified deployment automation.
// =============================================================================
package com.legacy.LegacyFramework;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;

// VIOLATION cr-java-0107: HttpServlet subclass intended for deployment in external WAR container
public class WarPackaging extends HttpServlet {

    // VIOLATION cr-java-0107: ServletConfig used — assumes WAR deployment into Tomcat/JBoss/WebLogic
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        // VIOLATION cr-java-0107: Reading init-params from web.xml — WAR-specific deployment config
        String dataDir = config.getInitParameter("dataDirectory");
        String maxConn = config.getInitParameter("maxConnections");
        System.out.println("Servlet initialised from web.xml params: dataDir=" + dataDir);
    }

    // VIOLATION cr-java-0107: doGet relying on external servlet container request handling
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // VIOLATION cr-java-0107: getRealPath assumes WAR is deployed and exploded on disk
        String webInfPath = getServletContext().getRealPath("/WEB-INF");
        System.out.println("WEB-INF path: " + webInfPath);

        // VIOLATION cr-java-0107: getResourceAsStream from WAR classpath
        InputStream is = getServletContext().getResourceAsStream(
                "/WEB-INF/config/app-config.xml");
        resp.getWriter().println("Loaded config from WAR WEB-INF.");
    }

    // VIOLATION cr-java-0107: ServletContextListener — registered in web.xml, WAR lifecycle
    public static class AppContextListener implements ServletContextListener {
        @Override
        public void contextInitialized(ServletContextEvent sce) {
            // VIOLATION cr-java-0107: WAR startup hook — no equivalent in embedded server / cloud
            System.out.println("WAR context initialised on: " +
                    sce.getServletContext().getServerInfo());
        }

        @Override
        public void contextDestroyed(ServletContextEvent sce) {
            System.out.println("WAR context destroyed.");
        }
    }

    // VIOLATION cr-java-0107: getServletContext().setAttribute used for app-wide WAR state
    public void storeApplicationWideState(String key, Object value) {
        // VIOLATION cr-java-0107: WAR context attribute store — per-instance, not cloud-shared
        getServletContext().setAttribute(key, value);
    }

    // VIOLATION cr-java-0107: Reading WAR-packaged resource by path
    public String loadHtmlTemplate(String templateName) throws IOException {
        // VIOLATION cr-java-0107: Path assumes WAR directory structure on app server disk
        InputStream is = getServletContext().getResourceAsStream(
                "/WEB-INF/templates/" + templateName + ".html");
        if (is == null) throw new FileNotFoundException("Template not found in WAR: " + templateName);
        return new String(is.readAllBytes());
    }
}
