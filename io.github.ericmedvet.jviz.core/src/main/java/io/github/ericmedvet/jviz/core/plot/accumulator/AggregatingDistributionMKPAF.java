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
import io.github.ericmedvet.jnb.datastructure.NamedFunction;
import io.github.ericmedvet.jnb.datastructure.Table;
import io.github.ericmedvet.jviz.core.plot.DistributionPlot;
import io.github.ericmedvet.jviz.core.plot.DistributionPlot.Data;
import io.github.ericmedvet.jviz.core.plot.XYPlot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class AggregatingDistributionMKPAF<E, K, L, X> extends AbstractMultipleKPAF<E, DistributionPlot, K, List<Data>, L, Map<L, Map<K, Map<Number, List<Number>>>>> {

  protected final Function<? super E, X> predicateValueFunction;
  private final Function<? super K, ? extends L> groupingFunction;
  private final Function<? super E, ? extends Number> xFunction;
  private final Function<? super E, ? extends Number> yFunction;
  private final Predicate<? super X> predicate;
  private final Function<List<Number>, Number> yReducerFunction;
  private final Function<SortedMap<Number, Number>, Number> aggregationFunction;
  private final DoubleRange yRange;

  public AggregatingDistributionMKPAF(
      Function<? super K, ? extends L> xSubplotFunction,
      Function<? super K, ? extends L> ySubplotFunction,
      Function<? super K, ? extends L> groupingFunction,
      Function<? super E, ? extends Number> xFunction,
      Function<? super E, ? extends Number> yFunction,
      Function<? super E, X> predicateValueFunction,
      Predicate<? super X> predicate,
      Function<List<Number>, Number> yReducerFunction,
      Function<SortedMap<Number, Number>, Number> aggregationFunction,
      DoubleRange yRange
  ) {
    super(xSubplotFunction, ySubplotFunction);
    this.groupingFunction = groupingFunction;
    this.xFunction = xFunction;
    this.yFunction = yFunction;
    this.predicateValueFunction = predicateValueFunction;
    this.predicate = predicate;
    this.yReducerFunction = yReducerFunction;
    this.aggregationFunction = aggregationFunction;
    this.yRange = yRange;
  }

  @Override
  protected int size(Map<L, Map<K, Map<Number, List<Number>>>> kMap) {
    return kMap.values()
        .stream()
        .mapToInt(
            rMap -> rMap.values()
                .stream()
                .mapToInt(Map::size)
                .sum()
        )
        .sum();
  }

  @Override
  protected List<Data> buildData(L xL, L yL, Map<L, Map<K, Map<Number, List<Number>>>> map) {
    return map.entrySet()
        .stream()
        .map(
            e -> new Data(
                FormattedFunction.format(groupingFunction).formatted(e.getKey()),
                e.getValue()
                    .values()
                    .stream()
                    .map(
                        m -> m.entrySet()
                            .stream()
                            .collect(
                                Collectors.toMap(
                                    Entry::getKey,
                                    me -> yReducerFunction.apply(me.getValue()),
                                    (v1, _) -> v1,
                                    TreeMap::new
                                )
                            )
                    )
                    .map(m -> aggregationFunction.apply(m).doubleValue())
                    .toList()
            )
        )
        .toList();
  }

  @Override
  protected DistributionPlot buildPlot(Table<L, L, List<Data>> data) {
    List<L> colIndexes = new ArrayList<>(data.colIndexes());
    List<L> rowIndexes = new ArrayList<>(data.rowIndexes());
    Grid<XYPlot.TitledData<List<Data>>> grid = Grid.create(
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
      subtitle = "→ %s, ↓ %s".formatted(
          NamedFunction.name(xSubplotFunction),
          NamedFunction.name(ySubplotFunction)
      );
    }
    return new DistributionPlot(
        "%s(%s vs. %s) distribution%s"
            .formatted(
                NamedFunction.name(aggregationFunction),
                NamedFunction.name(yFunction),
                NamedFunction.name(xFunction),
                subtitle.isEmpty() ? subtitle : (" (%s)".formatted(subtitle))
            ),
        NamedFunction.name(xSubplotFunction),
        NamedFunction.name(ySubplotFunction),
        NamedFunction.name(groupingFunction),
        NamedFunction.name(aggregationFunction),
        yRange,
        grid
    );
  }

  @Override
  protected Map<L, Map<K, Map<Number, List<Number>>>> init(L xL, L yL) {
    return new HashMap<>();
  }

  @Override
  protected Map<L, Map<K, Map<Number, List<Number>>>> update(
      L xL,
      L yL,
      Map<L, Map<K, Map<Number, List<Number>>>> map,
      E e,
      K k
  ) {
    X predicateValue = predicateValueFunction.apply(e);
    if (predicate.test(predicateValue)) {
      L lineL = groupingFunction.apply(k);
      map.computeIfAbsent(lineL, _ -> new HashMap<>())
          .computeIfAbsent(k, _ -> new HashMap<>())
          .computeIfAbsent(xFunction.apply(e), _ -> new ArrayList<>())
          .add(yFunction.apply(e));
    }
    return map;
  }

  @Override
  public String toString() {
    return "aggregatedDistributionMKPAF(xFunction=%s;yFunction=%s;aggregation=)".formatted(
        xFunction,
        yFunction
    );
  }
}