package arcadepro;

import java.io.Serializable;
import java.util.List;
import java.util.Random;

/**
 * Lightweight feed-forward neural network used by the Akinator game.
 * Single hidden layer, sigmoid activations, plain back-prop.
 *
 * Output size can be expanded at runtime when a new character is taught,
 * so the game can keep learning without a restart.
 */
public class NeuralNet implements Serializable {
    private static final long serialVersionUID = 1L;

    private double[][] wIH;     // input  -> hidden
    private double[][] wHO;     // hidden -> output
    private double[]   bH;
    private double[]   bO;
    private int inputSize, hiddenSize, outputSize;

    private transient Random random = new Random();

    public NeuralNet(int inputSize, int hiddenSize, int outputSize) {
        this.inputSize  = inputSize;
        this.hiddenSize = hiddenSize;
        this.outputSize = outputSize;
        initWeights();
    }

    private Random rng() {
        if (random == null) random = new Random();
        return random;
    }

    private void initWeights() {
        Random r = rng();
        wIH = new double[inputSize][hiddenSize];
        wHO = new double[hiddenSize][outputSize];
        bH  = new double[hiddenSize];
        bO  = new double[outputSize];
        for (int i = 0; i < inputSize; i++)
            for (int j = 0; j < hiddenSize; j++)
                wIH[i][j] = (r.nextDouble() - 0.5) * 0.5;
        for (int i = 0; i < hiddenSize; i++) {
            bH[i] = (r.nextDouble() - 0.5) * 0.5;
            for (int j = 0; j < outputSize; j++)
                wHO[i][j] = (r.nextDouble() - 0.5) * 0.5;
        }
        for (int i = 0; i < outputSize; i++)
            bO[i] = (r.nextDouble() - 0.5) * 0.5;
    }

    private double sigmoid(double x)      { return 1.0 / (1.0 + Math.exp(-x)); }
    private double sigmoidDeriv(double y) { return y * (1.0 - y); }

    public double[] predict(double[] input) {
        double[] h = new double[hiddenSize];
        for (int i = 0; i < hiddenSize; i++) {
            double s = bH[i];
            for (int j = 0; j < inputSize; j++) s += input[j] * wIH[j][i];
            h[i] = sigmoid(s);
        }
        double[] o = new double[outputSize];
        for (int i = 0; i < outputSize; i++) {
            double s = bO[i];
            for (int j = 0; j < hiddenSize; j++) s += h[j] * wHO[j][i];
            o[i] = sigmoid(s);
        }
        return o;
    }

    public void train(double[] input, double[] target, double lr) {
        double[] h = new double[hiddenSize];
        for (int i = 0; i < hiddenSize; i++) {
            double s = bH[i];
            for (int j = 0; j < inputSize; j++) s += input[j] * wIH[j][i];
            h[i] = sigmoid(s);
        }
        double[] o = new double[outputSize];
        for (int i = 0; i < outputSize; i++) {
            double s = bO[i];
            for (int j = 0; j < hiddenSize; j++) s += h[j] * wHO[j][i];
            o[i] = sigmoid(s);
        }
        double[] dO = new double[outputSize];
        for (int i = 0; i < outputSize; i++) dO[i] = (target[i] - o[i]) * sigmoidDeriv(o[i]);
        double[] dH = new double[hiddenSize];
        for (int i = 0; i < hiddenSize; i++) {
            double err = 0;
            for (int j = 0; j < outputSize; j++) err += dO[j] * wHO[i][j];
            dH[i] = err * sigmoidDeriv(h[i]);
        }
        for (int i = 0; i < hiddenSize; i++)
            for (int j = 0; j < outputSize; j++)
                wHO[i][j] += lr * dO[j] * h[i];
        for (int i = 0; i < outputSize; i++) bO[i] += lr * dO[i];
        for (int i = 0; i < inputSize; i++)
            for (int j = 0; j < hiddenSize; j++)
                wIH[i][j] += lr * dH[j] * input[i];
        for (int i = 0; i < hiddenSize; i++) bH[i] += lr * dH[i];
    }

    /** Train on multiple stored patterns for a character (used after teaching). */
    public void trainOnAllPatterns(List<double[]> patterns, int characterIndex, int totalCharacters) {
        double[] target = new double[totalCharacters];
        target[characterIndex] = 1.0;
        for (double[] p : patterns) {
            train(p, target, 0.15);
            // small noise variant for robustness
            double[] noisy = p.clone();
            Random r = rng();
            for (int j = 0; j < noisy.length; j++)
                if (r.nextDouble() < 0.05) noisy[j] = noisy[j] == 1.0 ? 0.0 : 1.0;
            train(noisy, target, 0.1);
        }
    }

    /** Add one new output neuron for a freshly taught character. */
    public void expandOutput() {
        int n = outputSize + 1;
        double[][] nW = new double[hiddenSize][n];
        double[]   nB = new double[n];
        Random r = rng();
        for (int i = 0; i < hiddenSize; i++) {
            for (int j = 0; j < outputSize; j++) nW[i][j] = wHO[i][j];
            nW[i][outputSize] = (r.nextDouble() - 0.5) * 0.1;
        }
        for (int i = 0; i < outputSize; i++) nB[i] = bO[i];
        nB[outputSize] = (r.nextDouble() - 0.5) * 0.1;
        wHO = nW; bO = nB; outputSize = n;
    }

    public int getInputSize()  { return inputSize;  }
    public int getOutputSize() { return outputSize; }
}
