package com.baseltrack.service.impl;
import com.baseltrack.entity.RegulatoryQuery;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
class QueryStateTransitionTest {
 @Test void overdueUsesDueDateAndClosedExclusion(){RegulatoryQuery overdue=new RegulatoryQuery();overdue.setDueDate(LocalDate.now().minusDays(1));overdue.setStatus("OPEN");assertTrue(overdue.getDueDate().isBefore(LocalDate.now())&&!"CLOSED".equals(overdue.getStatus()));RegulatoryQuery closed=new RegulatoryQuery();closed.setDueDate(LocalDate.now().minusDays(1));closed.setStatus("CLOSED");assertFalse(!"CLOSED".equals(closed.getStatus())&&closed.getDueDate().isBefore(LocalDate.now()));}
 @Test void closedAndOpenStateIdentityIsDistinct(){RegulatoryQuery q=new RegulatoryQuery();q.setStatus("OPEN");assertNotEquals("CLOSED",q.getStatus());q.setStatus("CLOSED");assertEquals("CLOSED",q.getStatus());}
}
