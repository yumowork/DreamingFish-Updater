package cn.dreamingfish.updater.management.cli;

import picocli.CommandLine;

import java.util.concurrent.CountDownLatch;

@CommandLine.Command(
        name = "web",
        description = "Run the authenticated Web management console"
)
final class WebCommand implements Runnable {
    @CommandLine.ParentCommand
    ManagementCli root;

    @Override
    public void run() {
        try (AdminWebServer server = new AdminWebServer(root)) {
            Thread shutdown = new Thread(server::close, "dfs-admin-web-shutdown");
            Runtime.getRuntime().addShutdownHook(shutdown);
            server.start();
            root.out().println(
                    "Web management console listening on http://" + root.settings().webHost() + ":"
                            + server.address().getPort() + "/");
            if (!java.nio.file.Files.isRegularFile(
                    root.settingsFile().getParent().resolve("management-web-auth.json"))) {
                root.out().println("First-time registration must be completed on the server at "
                        + "http://127.0.0.1:" + server.address().getPort()
                        + "/ (or through an SSH tunnel); remote registration is not allowed.");
            }
            try {
                new CountDownLatch(1).await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
