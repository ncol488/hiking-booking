package seg3x02.hikingsystem

import io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME
import io.cucumber.junit.platform.engine.Constants.OBJECT_FACTORY_PROPERTY_NAME
import org.junit.platform.suite.api.ConfigurationParameter
import org.junit.platform.suite.api.IncludeEngines
import org.junit.platform.suite.api.SelectClasspathResource
import org.junit.platform.suite.api.Suite

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("contracts/Browse_hikes.feature")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "seg3x02.hikingsystem.contracts")
@ConfigurationParameter(
    key = OBJECT_FACTORY_PROPERTY_NAME,
    value = "io.cucumber.core.backend.DefaultObjectFactory",
)
class ContractTestSuite
