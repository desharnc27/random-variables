/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package test;

import java.util.Arrays;
import jdk.jfr.Threshold;
import org.apache.commons.math3.distribution.TDistribution;
import randvar.SampleStatSummary;
import randvar.example.NormalDist;
import tools.Normal;
import tools.Student;

/**
 *
 * @author desharnc27
 */
public class StatisticalMeanTests {
    
    public static double[] buildMeanConfidenceInterval(double sampleMean,int n, double confidence, double sd, boolean knownVariance) {
        double tailProba = (1 - confidence) / 2;
        // threshValue is zValue or tValue
        double threshValue = knownVariance
                ? new Student(n - 1).calculateTscore(tailProba)
                : Normal.endPoint(1 - tailProba);
        double radius = threshValue * sd / Math.sqrt(n);
        System.out.println("sampleMean: " + sampleMean);
        System.out.println("sd: " + sd);
        System.out.println("n: " + n);
        System.out.println((knownVariance ? "t" : "z") + "Value: " + threshValue);
        System.out.println("radius: " + radius);
        return new double[]{sampleMean - radius, sampleMean + radius};
    }

    public static double[] buildMeanConfidenceInterval(SampleStatSummary sss, double confidence, double knownVariance) {
        int n = sss.getSampleSize();
        double sd = Math.sqrt(knownVariance < 0 ? sss.estSampVar() : knownVariance);
        double sampleMean = sss.espX(1);
        return buildMeanConfidenceInterval(sampleMean, n, confidence, sd, knownVariance >= 0);
    }

    public static double[] buildMeanConfidenceInterval(SampleStatSummary sss, double confidence) {
        return buildMeanConfidenceInterval(sss, confidence, -1);
    }

    public static boolean meanHypothesisTest(double significance,
            byte laterality, double mu,int n,
            double sampleMean, double sd,boolean knownVariance) {
        
        
        
        double tailProba = significance;
        if (laterality == 0) {
            tailProba /= 2;
        }
        
        

        String rejectOp;
        String acceptOP;
        String radiusSg;
        if (laterality == 0) {
            acceptOP = "=";
            rejectOp = "!=";
            radiusSg = "?";
        } else if (laterality < 0) {
            acceptOP = ">=";
            rejectOp = "<";
            radiusSg = "-";
        } else {
            acceptOP = "<=";
            rejectOp = ">";
            radiusSg = "+";
        }
        MyPrints.printflnIfHypothesis("H0: mu=%.3f", mu);
        MyPrints.printflnIfHypothesis("H1: mu%s%.3f", rejectOp, mu);
        
        
        MyPrints.printflnIfHypothesis("---- Main method calculations (from signifiance to threshold) ----");
        // threshValue is zValue or tValue
        double tableScore = knownVariance
                ? new Student(n - 1).calculateTscore(tailProba)
                : Normal.endPoint(1 - tailProba);

        
        
        MyPrints.printflnIfHypothesis("significance = %.3f",significance);
        MyPrints.printflnIfHypothesis("tailProba = %.3f",tailProba);
        String tString = "%s,%.3f}".formatted(knownVariance? "t_{%d".formatted(n-1): "z_{",significance);
        MyPrints.printflnIfHypothesis("|%sValue| = %s = %.3f",
                knownVariance ? "t" : "z",
                tString,
                tableScore);
        
        
        MyPrints.printlnIfHypothesis("sd= " + sd);
        MyPrints.printlnIfHypothesis("n= " + n);
        
        double radius = tableScore * sd / Math.sqrt(n);
        MyPrints.printflnIfHypothesis("radius=%s*sd/sqrt(n)=%.3f*%.3f/%d=%.3f",tString,tableScore,sd,n,radius);

        boolean reject;
        if (laterality == 0) {
            MyPrints.printflnIfHypothesis("Interval of not rejecting H0=[mu-radius,mu+radius]=[%.3f,%.3f]",
                    mu - radius, mu + radius);
            reject = mu - radius > sampleMean || sampleMean > mu + radius;
            MyPrints.printlnIfHypothesis("xbar= " + sampleMean);
            MyPrints.printflnIfHypothesis("%.3f is %s [%.3f,%.3f]", sampleMean,
                    reject ? "is out of" : "is within", mu - radius, mu + radius);

        } else {

            MyPrints.printflnIfHypothesis("H0 will be rejeted if xbar %s mu %s radius", rejectOp, radiusSg);
            MyPrints.printlnIfHypothesis("xbar= " + sampleMean);

            double threshold = mu + radius * laterality;
            MyPrints.printflnIfHypothesis("mu %s radius = %.3f", radiusSg, threshold);
            reject = threshold != sampleMean && (sampleMean < threshold == (laterality == -1));
            MyPrints.printflnIfHypothesis("%.3f %s %.3f", sampleMean, reject ? rejectOp : acceptOP, threshold);

        }
        
        MyPrints.printflnIfHypothesis("Assuming H0, the probability of obtaining at least as extreme sample mean "
                    + " (in direction of H1) as %.3f is %s %.3f",sampleMean, reject?"lower than":"at least",significance);
        
        MyPrints.printflnIfHypothesis("(Sample mean %.3f %s in the most extreme %.1f%%)",sampleMean,
                reject?"fell":"didn't fall",significance * 100);
        MyPrints.printflnIfHypothesis("Therefore H0 %s refuted",reject? "is":"cannot be");
        
        
        
        MyPrints.printflnIfHypothesis("---- Other way around calculations (from sample mean to p-value) ----");
        
        
        double tValue = (sampleMean - mu)  / sd * Math.sqrt(n);
        String tLabel = knownVariance ? "t-value" : "z-value";
        String tCumul = knownVariance ?
                "T(%.3f,%d)".formatted(tValue,n-1):
                "phi(%.3f)".formatted(tValue);
        
        
        MyPrints.printflnIfHypothesis("%s=(xbar - mu)/sd * Math.sqrt(n)=%.3f",tLabel,tValue);
        MyPrints.printflnIfHypothesis("%s = %.3f",tLabel,tValue);
        double cumulProba = knownVariance
                ? new TDistribution(n - 1).cumulativeProbability(tValue)
                : Normal.cumulativeProb(tValue);
        
        MyPrints.printflnIfHypothesis("%s=%.3f", tCumul, cumulProba);
        double pValue;
        switch (laterality) {
            case -1:
                pValue = cumulProba;
                break;
            case 1:
                pValue = 1 - cumulProba;
                break;
            case 0 :
                pValue = cumulProba > 0.5? (1 - cumulProba) * 2: 2 * cumulProba;
                break;
            default:
                throw new AssertionError();
        }
        MyPrints.printflnIfHypothesis("pValue=%.3f",pValue);
        MyPrints.printflnIfHypothesis("Therefore H0 %s refuted",reject? "is":"cannot be");
        
        return !reject;
        //return new double[]{sampleMean - radius, sampleMean + radius};
    }
    
    public static boolean meanHypothesisTest(double significance,
            byte laterality, double mu,SampleStatSummary sss,double knownVariance) {
        double sd = Math.sqrt(knownVariance < 0 ? sss.estSampVar() : knownVariance);
        double sampleMean = sss.espX(1);
        int n = sss.getSampleSize();
        return meanHypothesisTest(significance, laterality, mu, n, sampleMean, sd, knownVariance >= 0);     
    }
    
    

    public static void main0() {
        double xbar = 324.1;
        double sd = 130.6;
        
                
        double confidence = 0.95;
        int n = 852;
        buildMeanConfidenceInterval(xbar,n,confidence,sd, true);
       
    }

    public static void main1() {

        double mu = 176;
        double confidence = 0.7;
        double significance = 1 - confidence;
        double sd = 5;
        NormalDist menHeightLaw = new NormalDist(mu, sd);
        SampleStatSummary sss = menHeightLaw.makeRandSampleStats(100);

        meanHypothesisTest(significance, (byte) 1, mu, sss, -1);

    }
    
    public static void main2() {
        byte laterality  = 1;
        double mu =115;
        
        int n = 25;
        double xbar = 127.8;
        double sd = 30;
        double confidence = 0.95;
        double significance = 1 - confidence;
        boolean knownVariance = false;

        meanHypothesisTest(significance, laterality, mu, n, xbar, sd, knownVariance);

    }

    public static void main(String[] args) {
        main0();
    }

}
