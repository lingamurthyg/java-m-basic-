// =============================================================================
// RULE ID   : cr-java-0072
// RULE NAME : XML Configuration Files
// CATEGORY  : Configuration
// DESCRIPTION: Application relies on XML-based configuration files (Spring XML,
//              web.xml, struts-config.xml) that are difficult to override or modify
//              in cloud environments. These static configurations prevent runtime
//              environment-specific adjustments.
// =============================================================================
package com.legacy.Configuration;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.context.support.FileSystemXmlApplicationContext;

public class XmlConfigurationFiles {

    // VIOLATION cr-java-0072: ClassPathXmlApplicationContext loads bundled XML bean definitions
    private final ApplicationContext springContext;

    public XmlConfigurationFiles() {
        // VIOLATION cr-java-0072: Spring context loaded from classpath XML — static, immutable
        this.springContext = new ClassPathXmlApplicationContext(
                "applicationContext.xml",
                "beans-datasource.xml",
                "beans-security.xml"
        );
    }

    // VIOLATION cr-java-0072: FileSystemXmlApplicationContext from absolute local path
    public ApplicationContext loadProductionContext() {
        return new FileSystemXmlApplicationContext(
                // VIOLATION cr-java-0072: Hard-coded file system path to XML config
                "file:/opt/legacyapp/config/applicationContext-prod.xml"
        );
    }

    public Object getBean(String beanName) {
        // VIOLATION cr-java-0072: Beans defined in XML — no environment override without file change
        return springContext.getBean(beanName);
    }

    // VIOLATION cr-java-0072: Multiple XML config files loaded by convention naming
    public ApplicationContext buildContextForEnvironment(String env) {
        String[] configFiles = {
            "classpath:applicationContext.xml",
            "classpath:applicationContext-" + env + ".xml",   // VIOLATION cr-java-0072
            "classpath:datasource-" + env + ".xml"            // VIOLATION cr-java-0072
        };
        return new ClassPathXmlApplicationContext(configFiles);
    }

    public void demonstrateXmlWebConfig() {
        // VIOLATION cr-java-0072: web.xml descriptor patterns — references to XML deployment descriptors
        // web.xml typically contains:
        //   <context-param><param-name>contextConfigLocation</param-name>
        //     <param-value>classpath:applicationContext.xml</param-value></context-param>
        //   <listener><listener-class>ContextLoaderListener</listener-class></listener>
        // These are immutable once WAR is packaged — cannot be overridden at cloud deploy time.
        System.out.println("Application bootstrapped from web.xml + applicationContext.xml");
        System.out.println("No environment variable override supported without repackaging.");
    }
}
