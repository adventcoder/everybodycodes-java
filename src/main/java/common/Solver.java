package common;

public interface Solver {
    default void parse() throws Exception {
    }

    default Object p1() throws Exception {
        return null;
    }

    default Object p2() throws Exception {
        return null;
    }

    default Object p3() throws Exception {
        return null;
    }

    interface PartFunction {
        public Object apply(Solver solver) throws Exception;
    }
}
