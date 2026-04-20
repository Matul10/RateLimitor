package com.example.RateLimiter.rateLimiter.Service;

import com.example.RateLimiter.rateLimiter.Models.Token;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@Component
public class RateLimitorService {
    private Map<Integer, Token> tokenBucket = new HashMap<>();
    private int MAXCAPACITY = 5;
    private int TokenPerInterval = 2;
    private int REFRESHINTERVAL = 10;

    // HELPER METHODS
    private LocalDateTime getLastRefresh(int id){
        Token current = tokenBucket.get(id);
        return current.getLastRefresh();
    }

    private long getTimeElasped(int id,LocalDateTime newTime){
        LocalDateTime lastRefresh = getLastRefresh(id);
        long elapsedSeconds = ChronoUnit.SECONDS.between(lastRefresh,newTime);
        System.out.println("lr: " + lastRefresh + " ct : " + newTime + " es: " + elapsedSeconds);
        return elapsedSeconds;
    }

    private long newTokensToAdd(int id, long elapsedSeconds){
        long tokensToAdd = (elapsedSeconds/REFRESHINTERVAL) * TokenPerInterval;
        return tokensToAdd;
    }

    private LocalDateTime updatedRefreshTime(LocalDateTime newTime, long elapsedSeconds){
        long extraSeconds = elapsedSeconds % REFRESHINTERVAL;
        LocalDateTime updatedTime = newTime.minusSeconds(extraSeconds);
        return updatedTime;
    }

    public void printTokenBucket() {
        System.out.println("Token Bucket Status:");
        for (Map.Entry<Integer, Token> entry : tokenBucket.entrySet()) {
            Integer userId = entry.getKey();
            Token token = entry.getValue();
            System.out.println("UserID: " + userId +
                    ", Token Count: " + token.getTokenCount() +
                    ", Last Refresh: " + token.getLastRefresh());
        }
        if (tokenBucket.isEmpty()) {
            System.out.println("No users in the token bucket.");
        }
    }

    //PUBLIC METHOD

    public Boolean canPass(int id,LocalDateTime newTime){
        boolean ans = true;
        if(!tokenBucket.containsKey(id)){
            System.out.println(newTime);
            tokenBucket.put(id,new Token(TokenPerInterval-1,newTime));
        }else{
            long timeElapsedSinceLastRefresh = getTimeElasped(id,newTime);
            long newTokensToAdd = newTokensToAdd(id,timeElapsedSinceLastRefresh);
            long currentTokensCount = tokenBucket.get(id).getTokenCount();
            long updatedTokenCount = newTokensToAdd + currentTokensCount;
            updatedTokenCount = Math.min(updatedTokenCount,MAXCAPACITY);

            if(updatedTokenCount>=1){
                tokenBucket.get(id).setTokenCount(updatedTokenCount-1);
                if(newTokensToAdd>=1){
                    LocalDateTime newRefreshTime = updatedRefreshTime(newTime,timeElapsedSinceLastRefresh);
                    tokenBucket.get(id).setLastRefresh(newRefreshTime);
                }
            }else {
                ans = false;
            }

        }
        printTokenBucket();
        return ans;
    }




}
