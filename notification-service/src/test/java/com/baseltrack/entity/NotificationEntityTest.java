package com.baseltrack.entity;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class NotificationEntityTest {
 @Test void defaultsQueryToOpen(){assertEquals("OPEN",new RegulatoryQuery().getStatus());}
 @Test void storesBankReference(){var query=new RegulatoryQuery(); query.setBankId(4L); assertEquals(4L,query.getBankId());}
}
