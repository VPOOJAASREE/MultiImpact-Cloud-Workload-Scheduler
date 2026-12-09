
package com.ecosched;

import com.ecosched.core.*;
import com.ecosched.model.Job;
import com.ecosched.sim.*;
import com.ecosched.web.DashboardServer;
import java.nio.file.Path;
import java.util.*;

public final class Main {
    public static void main(String[] args) throws Exception {
        String cmd = args.length == 0 ? "help" : args[0];

        Map<String, String> o = new HashMap<>();
        for (int i = 1; i + 1 < args.length; i += 2) {
            o.put(args[i].replaceFirst("^--", ""), args[i + 1]);
        }

        World world = cmd.equals("help") ? null :
            new World(
                Path.of(o.getOrDefault("data", "data")),
                Double.parseDouble(
                    o.getOrDefault("transfer-kwh-per-gb", "0.01")),
                o.getOrDefault("env-dataset", "master")
            );

        switch (cmd) {
            case "serve" ->
                new DashboardServer(world).start(
                    Integer.parseInt(o.getOrDefault("port", "8080")));

            case "experiments" ->
                new ExperimentRunner(
                    world,
                    Integer.parseInt(o.getOrDefault("jobs", "200")),
                    Integer.parseInt(o.getOrDefault("seeds", "30"))
                ).runAll(Path.of(o.getOrDefault("out", "results")));

            case "demo" -> demo(world);

            default ->
                System.out.println(
                    "Usage: serve | experiments | demo   (see README.md)");
        }
    }

    private static void demo(World world) {
        List<Job> jobs = WorkloadGenerator.generate(
            WorkloadGenerator.Params.defaults(5),
            1,
            world.ctx.regions());

        Simulator sim = new Simulator(world.ctx);

        System.out.println(
            "Environmental data class: "
            + world.env.dataClass(world.regionIds.get(0)));

        for (Strategy s : List.of(
                new Strategy.Conventional(),
                new Strategy.CarbonOnly(),
                world.multiImpactStrategy())) {

            System.out.println("\n=== " + s.name() + " ===");

            for (Decision d :
                    sim.run(jobs, s, world.env, world.env, true)
                        .decisions()) {

                System.out.printf(
                    Locale.ROOT,
                    "job %d: %s%n   %s%n",
                    d.jobId(),
                    d.status(),
                    d.rationale());
            }
        }
    }
}
