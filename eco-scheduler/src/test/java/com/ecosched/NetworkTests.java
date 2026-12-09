package com.ecosched;

import com.ecosched.core.CapacityTimeline;
import com.ecosched.env.CsvEnvData;
import java.io.IOException;
import java.nio.file.*;

public final class NetworkTests {
    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS  " + name);
    }

    public static void main(String[] args) throws IOException {
        CapacityTimeline tl = new CapacityTimeline(new World(Path.of("data")).ctx);
        check(Math.abs(tl.linkFinish("us-east-1", "eu-central-1", 0, 1.5) - 1.5) < 1e-9, "idle link");
        tl.reserveLink("us-east-1", "eu-central-1", 0, 1.5);
        check(Math.abs(tl.linkFinish("eu-central-1", "us-east-1", 0, 1.0) - 2.5) < 1e-9, "second transfer queues");
        check(tl.linkFinish("us-east-1", "ap-south-1", 0, 1.0) == 1.0, "other link unaffected");
        check(Double.isInfinite(tl.linkFinish("us-east-1", "eu-central-1", 0, 1000)), "beyond horizon");

        Path f = Files.createTempFile("env", ".csv");
        Files.writeString(f, "region,slot,co2,so2,nox,pm25,data_class\nx,0,1,1,1,1,MODELED\nx,2,1,1,1,1,MODELED\n");
        boolean rejected = false;
        try { CsvEnvData.load(f); } catch (IOException e) { rejected = true; }
        check(rejected, "missing slot rejected");
    }
}
