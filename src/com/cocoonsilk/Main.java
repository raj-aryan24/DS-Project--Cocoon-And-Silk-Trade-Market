package com.cocoonsilk;

import com.cocoonsilk.server.WebServer;
import com.cocoonsilk.service.MarketplaceService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Cocoon and Silk Marketplace - entry point.
 *
 *   java -cp out com.cocoonsilk.Main          -> starts the web app on http://localhost:8080
 *   java -cp out com.cocoonsilk.Main 9090     -> use another port
 */
public class Main {

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;

        Path webRoot = Paths.get("web").toAbsolutePath().normalize();
        if (!Files.isDirectory(webRoot)) {
            System.err.println("Could not find the 'web' folder. Run this program from the project root folder.");
            System.exit(1);
        }

        MarketplaceService service = new MarketplaceService(true);
        new WebServer(service, webRoot).start(port);

        System.out.println("==============================================");
        System.out.println("   Cocoon and Silk Marketplace is running");
        System.out.println("   Open:  http://localhost:" + port);
        System.out.println("   Press Ctrl + C to stop");
        System.out.println("==============================================");
    }
}
