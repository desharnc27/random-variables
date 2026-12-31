/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package test;

/**
 *
 * @author desharnc27
 */
public class MyPrints {
    
    public static void println(String s){
        System.out.println(s);
    }
    public static void printf(String s, Object ... args){
        System.out.printf(s,args);
    }
    
    private static final boolean HYPOTHESIS_PRINTS = true;
    
    public static void printlnIfHypothesis(String s){
        if (HYPOTHESIS_PRINTS)
            println(s);
    }
    public static void printfIfHypothesis(String s,Object ... args){
        if (HYPOTHESIS_PRINTS)
            printf(s,args);
    }
    public static void printflnIfHypothesis(String s,Object ... args){
        printfIfHypothesis(s + "\n", args);      
    }
}
