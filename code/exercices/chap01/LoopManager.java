package code.exercices.chap01;

import java.util.Random;
import java.util.Scanner;

public class LoopManager {

    public void findPrimeNumbers(int limit){

        for (int i = 1; i <= limit; i++){
            if (isPrime(i)) System.out.println(i + " is prime");
        }

    }

    public int factorial(int n){
        return n == 1 ? 1 : n * factorial(n - 1);
    }

    public void randomGuess(){
        //on va generer un guess random entre 0..100
        Scanner sc = new Scanner(System.in);
        int userEntry;
        int random = new Random().nextInt(100);
        //entré user
        do{
            System.out.println("Enter a number between 0 and 100");
            userEntry = sc.nextInt();

            if (userEntry < random){
                System.out.println("Plus");
            }else if (userEntry > random){
                System.out.println("Less");
            }else if (userEntry == random){
                System.out.println("WIN");
            }
        }while(userEntry != random);

    }

    private boolean isPrime(int n){
        if(n < 2) return false;
        for(int i=2; i <= Math.sqrt(n); i++){
            if (n % i == 0) return false;
        }
        return true;
    }
}
