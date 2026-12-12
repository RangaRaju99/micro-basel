package com.baseltrack.entity;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ConfigurationEntityTest {
 @Test void storesConfigurationKeyAndValue(){var value=new SystemConfiguration(); value.setConfigKey("REPORTING_ENABLED"); value.setConfigValue("true"); assertEquals("REPORTING_ENABLED",value.getConfigKey()); assertEquals("true",value.getConfigValue());}
 @Test void defaultsCodeMasterToActive(){assertEquals("ACTIVE",new CodeMaster().getStatus());}
}
