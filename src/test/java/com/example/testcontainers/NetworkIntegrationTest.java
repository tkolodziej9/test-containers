package com.example.testcontainers;

import org.junit.Test;
import org.testcontainers.containers.Container;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.utility.DockerImageName;

import java.io.IOException;

public class NetworkIntegrationTest {

    @Test
    public void network_test() throws IOException, InterruptedException {
        try (
                Network network = Network.newNetwork();
                GenericContainer<?> foo = new GenericContainer<>(DockerImageName.parse("alpine:3.20"))
                        .withNetwork(network)
                        .withNetworkAliases("foo")
                        .withCommand("/bin/sh", "-c", "while true ; do printf 'HTTP/1.1 200 OK\\\\n\\\\nyay' | nc -l -p 8080; done");
                GenericContainer<?> bar = new GenericContainer<>(DockerImageName.parse("alpine:3.20"))
                        .withNetwork(network)
                        .withCommand("top")
        ) {
            foo.start();
            bar.start();

            String response = bar.execInContainer("wget", "-O", "-", "http://foo:8080").getStdout();
            System.out.println(response);

            Container.ExecResult lsResult = bar.execInContainer("ls", "-la", "/");
            System.out.println("exit code is: " + lsResult.getExitCode());
            System.out.println(lsResult.getStdout());
        }
    }

}
