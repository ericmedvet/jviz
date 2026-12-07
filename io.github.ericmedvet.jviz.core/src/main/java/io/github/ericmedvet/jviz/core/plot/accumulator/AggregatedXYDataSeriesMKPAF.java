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
package io.github.ericmedvet.jviz.core.plot.accumulator;

import io.github.ericmedvet.jnb.datastructure.DoubleRange;
import io.github.ericmedvet.jnb.datastructure.FormattedFunction;
import io.github.ericmedvet.jnb.datastructure.Grid;
import io.github.ericmedvet.jnb.datastructure.HashMapTable;
import io.github.ericmedvet.jnb.datastructure.NamedFunction;
import io.github.ericmedvet.jnb.datastructure.Table;
import io.github.ericmedvet.jviz.core.plot.RangedValue;
import io.github.ericmedvet.jviz.core.plot.Value;
import io.github.ericmedvet.jviz.core.plot.XYDataSeries;
import io.github.ericmedvet.jviz.core.plot.XYDataSeriesPlot;
import io.github.ericmedvet.jviz.core.plot.XYPlot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public abstract class AggregatedXYDataSeriesMKPAF<E, K, L> extends AbstractMultipleKPAF<E, XYDataSeriesPlot, K, List<XYDataSeries>, L, Table<Number, L, Map<K, List<Number>>>> {

  private final Function<? super K, ? extends L> groupingFunction;
  private final Function<? super E, ? extends Number> yFunction;
  private final Function<List<Number>, Number> valueAggregator;
  private final Function<List<Number>, Number> minAggregator;
  private final Function<List<Number>, Number> maxAggregator;
  private final UnaryOperator<List<Number>> rFilter;
  private final DoubleRange xRange;
  private final DoubleRange yRange;

  public AggregatedXYDataSeriesMKPAF(
      Function<? super K, ? extends L> xSubplotFunction,
      Function<? super K, ? extends L> ySubplotFunction,
      Function<? super K, ? extends L> groupingFunction,
      Function<? super E, ? extends Number> yFunction,
      Function<List<Number>, Number> valueAggregator,
      Function<List<Number>, Number> minAggregator,
      Function<List<Number>, Number> maxAggregator,
      UnaryOperator<List<Number>> rFilter,
      DoubleRange xRange,
      DoubleRange yRange
  ) {
    super(xSubplotFunction, ySubplotFunction);
    this.groupingFunction = groupingFunction;
    this.yFunction = yFunction;
    this.valueAggregator = valueAggregator;
    this.minAggregator = minAggregator;
    this.maxAggregator = maxAggregator;
    this.rFilter = rFilter;
    this.xRange = xRange;
    this.yRange = yRange;
  }

  @Override
  protected int size(Table<Number, L, Map<K, List<Number>>> table) {
    return table.values()
        .stream()
        .mapToInt(
            map -> map.values()
                .stream()
                .mapToInt(List::size)
                .sum()
        )
        .sum();
  }

  @Override
  protected List<XYDataSeries> buildData(L xL, L yL, Table<Number, L, Map<K, List<Number>>> table) {
    return table.colIndexes()
        .stream()
        .map(
            lineL -> XYDataSeries.of(
                FormattedFunction.format(groupingFunction).formatted(lineL),
                table.column(lineL)
                    .entrySet()
                    .stream()
                    .filter(e -> e.getValue() != null)
                    .map(
                        e -> {
                          List<Number> values = e.getValue()
                              .values()
                              .stream()
                              .map(rFilter)
                              .flatMap(List::stream)
                              .toList();
                          return new XYDataSeries.Point(
                              Value.of(e.getKey().doubleValue()),
                              RangedValue.of(
                                  valueAggregator
                                      .apply(values)
                                      .doubleValue(),
                                  minAggregator
                                      .apply(values)
                                      .doubleValue(),
                                  maxAggregator
                                      .apply(values)
                                      .doubleValue()
                              )
                          );
                        }
                    )
                    .toList()
            )
                .sorted()
        )
        .toList();
  }

  @Override
  protected XYDataSeriesPlot buildPlot(Table<L, L, List<XYDataSeries>> data) {
    List<L> colIndexes = new ArrayList<>(data.colIndexes());
    List<L> rowIndexes = new ArrayList<>(data.rowIndexes());
    Grid<XYPlot.TitledData<List<XYDataSeries>>> grid = Grid.create(
        data.nOfColumns(),
        data.nOfRows(),
        (x, y) -> new XYPlot.TitledData<>(
            FormattedFunction.format(xSubplotFunction)
                .formatted(colIndexes.get(x)),
            FormattedFunction.format(ySubplotFunction)
                .formatted(rowIndexes.get(y)),
            data.get(x, y)
        )
    );
    String subtitle = "";
    if (grid.w() > 1 && grid.h() == 1) {
      subtitle = "→ %s".formatted(NamedFunction.name(xSubplotFunction));
    } else if (grid.w() == 1 && grid.h() > 1) {
      subtitle = "↓ %s".formatted(NamedFunction.name(ySubplotFunction));
    } else if (grid.w() > 1 && grid.h() > 1) {
      subtitle = "→ %s, ↓ %s".formatted(NamedFunction.name(xSubplotFunction), NamedFunction.name(ySubplotFunction));
    }
    return new XYDataSeriesPlot(
        "%s vs. %s%s"
            .formatted(
                NamedFunction.name(yFunction),
                xName(),
                subtitle.isEmpty() ? subtitle : (" (%s)".formatted(subtitle))
            ),
        NamedFunction.name(xSubplotFunction),
        NamedFunction.name(ySubplotFunction),
        xName(),
        NamedFunction.name(yFunction),
        xRange,
        yRange,
        grid
    );
  }

  @Override
  protected Table<Number, L, Map<K, List<Number>>> init(L xL, L yL) {
    return new HashMapTable<>();
  }

  @Override
  protected Table<Number, L, Map<K, List<Number>>> update(
      L xL,
      L yL,
      Table<Number, L, Map<K, List<Number>>> table,
      E e,
      K k
  ) {
    Number x = xValue(e, k);
    L groupL = groupingFunction.apply(k);
    Map<K, List<Number>> values = table.get(x, groupL);
    if (values == null) {
      values = new HashMap<>();
      table.set(x, groupL, values);
    }
    values.computeIfAbsent(k, _ -> new ArrayList<>()).add(yFunction.apply(e));
    return table;
  }

  @Override
  public String toString() {
    return "aggregatedXyMKPAF(xFunction=" + xName() + ";yFunction=" + yFunction + ')';
  }

  protected abstract Number xValue(E e, K k);

  protected abstract String xName();
}