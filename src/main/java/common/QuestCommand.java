package common;

import java.io.IOException;
import java.util.concurrent.Callable;
import java.util.function.Function;

import lombok.RequiredArgsConstructor;
import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(mixinStandardHelpOptions = true)
@RequiredArgsConstructor
public class QuestCommand implements Callable<Integer> {
    public final int event;
    public final int quest;
    private final Function<String, ? extends Solver> solverFactory;

    public Integer call() throws IOException {
        System.out.println("Specify a part to run. Use --help to see available parts.");
        return 0;
    }

    public void main(String[] args) {
        CommandLine commandLine = new CommandLine(this);
        commandLine.addSubcommand("p1", makePartCommand(1, Solver::p1));
        commandLine.addSubcommand("p2", makePartCommand(1, Solver::p2));
        commandLine.addSubcommand("p3", makePartCommand(1, Solver::p3));
        System.exit(commandLine.execute(args));
    }

    private PartCommand makePartCommand(int part, Solver.PartFunction partFunction) {
        return new PartCommand(event, quest, part, solverFactory, partFunction);
    }
}
