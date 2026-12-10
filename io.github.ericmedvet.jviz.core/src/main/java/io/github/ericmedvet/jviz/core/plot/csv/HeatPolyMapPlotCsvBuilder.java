/*-
 * ========================LICENSE_START=================================
 * jviz-core
 * %%
 * Copyright (C) 2024 - 2026 Eric Medvet
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * =========================LICENSE_END==================================
 */
/*
 * Copyright 2026 eric
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.ericmedvet.jviz.core.plot.csv;

import io.github.ericmedvet.jnb.datastructure.Utils;
import io.github.ericmedvet.jviz.core.geometry.Polygon;
import io.github.ericmedvet.jviz.core.plot.HeatPolyMapPlot;
import io.github.ericmedvet.jviz.core.plot.XYPlot.TitledData;
import java.io.IOException;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.commons.csv.CSVPrinter;

public class HeatPolyMapPlotCsvBuilder extends AbstractCsvBuilder<HeatPolyMapPlot> {

  public HeatPolyMapPlotCsvBuilder(Configuration c) {
    super(c);
  }

  @Override
  public String apply(HeatPolyMapPlot p) {
    StringWriter sw = new StringWriter();
    try (CSVPrinter csvPrinter = new CSVPrinter(sw, c.getCSVFormat())) {
      csvPrinter.printRecord(
          processRecord(
              List.of(
                  p.xTitleName(),
                  p.yTitleName(),
                  "value",
                  "polygon"
              )
          )
      );
      for (TitledData<Map<Polygon, Double>> d : p.dataGrid().values()) {
        for (Map.Entry<Polygon, Double> e : d.data().entrySet()) {
          csvPrinter.printRecord(
              Utils.concat(
                  processRecord(
                      List.of(
                          d.xTitle(),
                          d.yTitle(),
                          e.getValue()
                      )
                  ),
                  e.getKey()
                      .vertexes()
                      .stream()
                      .map(
                          v -> formatDouble(v.x()) + c.heatPolyMapPlot().coordinateDelimiter() + formatDouble(v.y())
                      )
                      .collect(Collectors.joining(c.heatPolyMapPlot().pointDelimiter()))
              )
          );
        }
      }
      return sw.toString();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}