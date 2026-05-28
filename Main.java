import java.util.*;

class Main {

    public enum Direction { L, R }

    public static class Transition {
        String nextState;
        char writeSymbol;
        Direction direction;

        public Transition(String nextState, char writeSymbol, Direction direction) {
            this.nextState = nextState;
            this.writeSymbol = writeSymbol;
            this.direction = direction;
        }
    }

    private static class TransitionKey {
        String state;
        char symbol;

        public TransitionKey(String state, char symbol) {
            this.state = state;
            this.symbol = symbol;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof TransitionKey)) return false;
            TransitionKey other = (TransitionKey) obj;
            return this.symbol == other.symbol && this.state.equals(other.state);
        }

        @Override
        public int hashCode() {
            return state.hashCode() * 31 + symbol;
        }
    }

    private final Set<String> states;
    private final Set<Character> inputAlphabet;
    private final Set<Character> tapeAlphabet;
    private final Map<TransitionKey, Transition> transitionFunction;
    private final String initialState;
    private final Set<String> finalStates;
    private final char blankSymbol;

    private final Map<Integer, Character> tape;
    private int headPosition;
    private String currentState;
    
    private boolean visitedQ2 = false;

    public Main(Set<String> states, Set<Character> inputAlphabet,
                Set<Character> tapeAlphabet, String initialState,
                Set<String> finalStates, char blankSymbol) {
        this.states = states;
        this.inputAlphabet = inputAlphabet;
        this.tapeAlphabet = tapeAlphabet;
        this.initialState = initialState;
        this.finalStates = finalStates;
        this.blankSymbol = blankSymbol;
        this.transitionFunction = new HashMap<>();
        this.tape = new HashMap<>();
    }

    public void addTransition(String fromState, char readSymbol, String toState,
                              char writeSymbol, Direction dir) {
        if (!states.contains(fromState) || !states.contains(toState))
            throw new IllegalArgumentException("Stare invalidă: " + fromState + " -> " + toState);
        if (!tapeAlphabet.contains(readSymbol) || !tapeAlphabet.contains(writeSymbol))
            throw new IllegalArgumentException("Simbol invalid: " + readSymbol + " sau " + writeSymbol);
        transitionFunction.put(new TransitionKey(fromState, readSymbol),
                new Transition(toState, writeSymbol, dir));
    }

    public void initialize(String inputWord) {
        tape.clear();
        for (char c : inputWord.toCharArray()) {
            if (!inputAlphabet.contains(c))
                throw new IllegalArgumentException("Simbol invalid: " + c);
        }
        for (int i = 0; i < inputWord.length(); i++) {
            tape.put(i, inputWord.charAt(i));
        }
        headPosition = 0;
        currentState = initialState;
        visitedQ2 = false; // se reseteaza la fiecare initializare noua
    }

    public boolean run(boolean verbose) {
        while (true) {
            char currentSymbol = tape.getOrDefault(headPosition, blankSymbol);

            if ("q2".equals(currentState)) {
                visitedQ2 = true;
            }

            if (verbose) printCurrentConfiguration();

            if (finalStates.contains(currentState)) {
                if (verbose) System.out.println(">> [ACCEPT]");
                return true;
            }

            Transition t = transitionFunction.get(new TransitionKey(currentState, currentSymbol));
            if (t == null) {
                if (verbose) System.out.println(">> [RESPINGE] - Lipsă tranziție pentru starea " + currentState + " cu simbolul '" + currentSymbol + "'");
                return false;
            }

            tape.put(headPosition, t.writeSymbol);
            currentState = t.nextState;
            headPosition += (t.direction == Direction.R) ? 1 : -1;
        }
    }
    
    public boolean hasVisitedQ2() {
        return visitedQ2;
    }

    private void printCurrentConfiguration() {
        int min = tape.keySet().stream().min(Integer::compareTo).orElse(headPosition);
        int max = tape.keySet().stream().max(Integer::compareTo).orElse(headPosition);
        min = Math.min(min, headPosition);
        max = Math.max(max, headPosition);

        StringBuilder sb = new StringBuilder("Bandă: ");
        for (int i = min; i <= max; i++) {
            char s = tape.getOrDefault(i, blankSymbol);
            sb.append(i == headPosition ? "[" + s + "]" : " " + s + " ");
        }
        sb.append(" | Stare: ").append(currentState);
        System.out.println(sb);
    }

    public static void main(String[] args) {
        Set<String> Q = new HashSet<>(Set.of("q0", "q1", "q2", "q3", "q4", "q5"));
        Set<Character> Sigma = new HashSet<>(Set.of('0', '1'));
        Set<Character> Gamma = new HashSet<>(Set.of('0', '1', 'X', 'B'));
        Set<String> F = new HashSet<>(Set.of("q5"));

        Main tm = new Main(Q, Sigma, Gamma, "q0", F, 'B');

        tm.addTransition("q0", 'X', "q0", 'X', Direction.R); 
        tm.addTransition("q0", '0', "q1", 'X', Direction.R); 
        tm.addTransition("q0", '1', "q2", 'X', Direction.R); 
        tm.addTransition("q0", 'B', "q4", 'B', Direction.L); 

        tm.addTransition("q1", '0', "q1", '0', Direction.R); 
        tm.addTransition("q1", 'X', "q1", 'X', Direction.R); 
        tm.addTransition("q1", '1', "q3", 'X', Direction.L); 

        tm.addTransition("q2", '1', "q2", '1', Direction.R); 
        tm.addTransition("q2", 'X', "q2", 'X', Direction.R); 
        tm.addTransition("q2", '0', "q3", 'X', Direction.L); 

        tm.addTransition("q3", '0', "q3", '0', Direction.L);
        tm.addTransition("q3", '1', "q3", '1', Direction.L);
        tm.addTransition("q3", 'X', "q3", 'X', Direction.L);
        tm.addTransition("q3", 'B', "q0", 'B', Direction.R); 

        tm.addTransition("q4", 'X', "q4", 'X', Direction.L);
        tm.addTransition("q4", 'B', "q5", 'B', Direction.R); 

        Scanner scanner = new Scanner(System.in);
        System.out.print("Introdu inputul: ");
        String input = scanner.nextLine();

        System.out.println("\nTest pentru: " + input);
        tm.initialize(input);
        boolean accepted = tm.run(true);

        System.out.println(accepted ? "\nRezultat: ACCEPTAT" : "\nRezultat: RESPINS");
        
        System.out.println("A trecut prin starea q2? " + (tm.hasVisitedQ2() ? "DA" : "NU"));
    }
}