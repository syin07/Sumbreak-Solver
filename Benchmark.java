import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Map;
import java.util.HashMap;

class Testing {
    static int argmax(List<Long> ar) {
        int mxInd = 0;
        for (int i=0; i<ar.size(); i++) {
            if (ar.get(i) > ar.get(mxInd)) {
                mxInd = i;
            }
        }
        return mxInd;
    }

    static int argmin(List<Long> ar) {
        int mnInd = 0;
        for (int i=0; i<ar.size(); i++) {
            if (ar.get(i) < ar.get(mnInd)) {
                mnInd = i;
            }
        }
        return mnInd;
    }

    static void printStats(List<? extends java.lang.Number> sorted) {
        if (sorted.isEmpty()) {
            System.out.println("No trials.");
            return;
        }

        double sum = 0;
        for (java.lang.Number v : sorted) {
            sum += v.doubleValue();
        }
        double mean = sum / sorted.size();

        System.out.printf("trials: %d%n", sorted.size());
        System.out.printf("mean:   %.1f%n", mean);
        System.out.printf("median: %.1f%n", percentile(sorted, 50));
        System.out.printf("p10:    %.1f%n", percentile(sorted, 10));
        System.out.printf("p90:    %.1f%n", percentile(sorted, 90));
    }

    static double percentile(List<? extends java.lang.Number> sorted, double p) {
        int rank = (int) Math.ceil(p / 100.0 * sorted.size());
        return sorted.get(Math.max(rank, 1) - 1).doubleValue();
    }

    public static void main(String[] args) {
        int boardSize = Integer.parseInt(args[0]);
        int maxVal = Integer.parseInt(args[1]);
        int numTrials = Integer.parseInt(args[2]);
        
        Generator generator = new Generator();

        List<Long> trialNodeCounts = new ArrayList<>();
        List<Double> trialRuntimes = new ArrayList<>();
        List<Board> generatedBoards = new ArrayList<>();
        List<Solution> generatedSolutions = new ArrayList<>();
        
        for (int trial = 1; trial<=numTrials; trial++) {
            GeneratedBoard generated = generator.generate(boardSize, maxVal, trial); // using trial number as the seed
            Board board = generated.board();
            Solution solution = generated.solution();
            
            Solver solver = new RecursiveSolver(true, false, false);
            
            long start = System.nanoTime();

            solver.solve(board);

            long end = System.nanoTime();

            long elapsed = end - start;
            double elapsedMillis = elapsed / 1_000_000.0;

            trialNodeCounts.add(solver.nodeCount());
            trialRuntimes.add(elapsedMillis);
            generatedBoards.add(board);
            generatedSolutions.add(solution);
            
            System.out.println("Trial " + trial + " completed.");
        }
    
        Renderer renderer = new Renderer();
        System.out.println("max node count: " + trialNodeCounts.get(argmax(trialNodeCounts)));
        renderer.saveGif(generatedBoards.get(argmax(trialNodeCounts)), generatedSolutions.get(argmax(trialNodeCounts)), "longest");
        System.out.println("min node count: " + trialNodeCounts.get(argmin(trialNodeCounts)));
        renderer.saveGif(generatedBoards.get(argmin(trialNodeCounts)), generatedSolutions.get(argmin(trialNodeCounts)), "shortest");

        Collections.sort(trialNodeCounts);
        Collections.sort(trialRuntimes);
        
        // for each thing report: mean, median, 10th percentile, 90th percentile
        System.out.println("Node counts:");
        Testing.printStats(trialNodeCounts);
        System.out.println("\nRuntimes:");
        printStats(trialRuntimes);
    }
}
