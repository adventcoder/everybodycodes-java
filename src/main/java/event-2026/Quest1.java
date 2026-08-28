import common.QuestCommand;
import common.Solver;
import common.utils.ArrayEx;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class Quest1 implements Solver {
    public static void main(String[] args) {
        new QuestCommand(2025, 1, Quest1::new).main(args);
    }

    private final String note;
    private String[] names;
    private int[] steps;

    @Override
    public void parse() {
        String[] chunks = note.split("\n\n");
        names = chunks[0].split(",");
        steps = ArrayEx.mapToInt(chunks[1].split(","), this::parseStep);
    }

    private int parseStep(String step) {
        return Integer.parseInt(step.replace('L', '-').replace('R', '+'));
    }

    @Override
    public String p1() {
        int i = 0;
        for (int step : steps)
            i = Math.min(Math.max(i + step, 0), names.length - 1);
        return names[i];
    }

    @Override
    public String p2() {
        int i = 0;
        for (int step : steps)
            i = Math.floorMod(i + step, names.length);
        return names[i];
    }

    @Override
    public String p3() {
        for (int step : steps) {
            int i = Math.floorMod(step, names.length);
            ArrayEx.swap(names, 0, i);
        }
        return names[0];
    }
}
