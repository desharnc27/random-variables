/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package tools;
import org.apache.commons.math3.distribution.TDistribution;
/**
 *
 * @author desharnc27
 */
public class Student extends Function1P{
    int v;
    public Student(int v){
        this.v = v;
    }
    @Override
    public double f(double x) {
        return MiscFunctions.StudentDensity(x, v);
    }
    
    public double calculateTscore(double gamma) {
        // Create a t-distribution with the given degrees of freedom
        TDistribution tDistribution = new TDistribution(v);
        
        // Calculate the t-score such that the probability of exceeding it is gamma
        double tScore = tDistribution.inverseCumulativeProbability(1- gamma);
        
        return tScore;
    }
    
    
}
