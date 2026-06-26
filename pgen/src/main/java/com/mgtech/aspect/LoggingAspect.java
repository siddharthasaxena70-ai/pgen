package com.mgtech.aspect;

import com.mgtech.dto.jira.JiraConnectionRequestDTO;
import com.mgtech.dto.jira.TestConnection;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Before("execution(* com.mgTech.handler.*.*(..)) || execution(* com.mgTech.service.*.*(..))")
    public void logBeforeMethod(JoinPoint joinPoint) {
        log.info("Entering method: {} with arguments: {}", joinPoint.getSignature().toShortString(), maskSensitiveData(joinPoint.getArgs()));
    }

    @AfterReturning(pointcut = "execution(* com.mgTech.handler.*.*(..)) || execution(* com.mgTech.service.*.*(..))", returning = "result")
    public void logAfterMethod(JoinPoint joinPoint, Object result) {
        log.info("Exiting method: {} with result: {}", joinPoint.getSignature().toShortString(), result);
    }

    private String maskSensitiveData(Object[] args) {
        if (args == null) {
            return "null";
        }
        StringBuilder maskedArgs = new StringBuilder();
        for (Object arg : args) {
            if (arg instanceof String) {
                maskedArgs.append(maskToken((String) arg)).append(", ");
            } else if (arg instanceof TestConnection) {
                TestConnection testConnection = (TestConnection) arg;
                maskedArgs.append("TestConnection(jiraUrl=" + testConnection.getJiraUrl() + ", jiraUserEmail=" + testConnection.getJiraUserEmail() + ", jiraApiToken=*****)").append(", ");
            } else if (arg instanceof JiraConnectionRequestDTO) {
                JiraConnectionRequestDTO jiraConnectionRequestDTO = (JiraConnectionRequestDTO) arg;
                maskedArgs.append("JiraConnectionRequestDTO(connectionName=" + jiraConnectionRequestDTO.getConnectionName()
                        + ", sourceJiraUrl=" + jiraConnectionRequestDTO.getSourceJiraUrl()
                        + ", sourceJiraUserEmail=" + jiraConnectionRequestDTO.getSourceJiraUserEmail()
                        + ", sourceJiraApiToken=*****, destinationJiraUrl=" + jiraConnectionRequestDTO.getDestinationJiraUrl()
                        + ", destinationUserJiraEmail=" + jiraConnectionRequestDTO.getDestinationUserJiraEmail()
                        + ", destinationApiJiraToken=*****, region=" + jiraConnectionRequestDTO.getRegion() + ")").append(", ");
            } else {
                maskedArgs.append(arg.toString()).append(", ");
            }
        }
        return maskedArgs.toString();
    }

    private String maskToken(String token) {
        if (token.length() > 10) {
            return token.substring(0, 5) + "*****" + token.substring(token.length() - 5);
        } else {
            return "*****";
        }
    }
}
