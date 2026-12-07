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
package io.github.ericmedvet.jviz.core.geometry;

import static org.assertj.core.api.Assertions.*;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class PolygonTest {

  @Test
  void area() {
    assertThat(
        Polygon.of(
            List.of(
                new Point(1, 2),
                new Point(3, 2),
                new Point(3, 1),
                new Point(1, 1)
            )
        ).area()
    )
        .as("area of rectangle 2x1")
        .isEqualTo(2d);
    assertThat(
        Polygon.of(
            List.of(
                new Point(0, 0),
                new Point(5, 0),
                new Point(0, 3)
            )
        ).area()
    )
        .as("area of triangle 5x3")
        .isEqualTo(7.5d);
    assertThat(
        Polygon.of(
            Stream.of(
                new Point(0, 0),
                new Point(5, 0),
                new Point(0, 3)
            ).map(p -> p.sum(new Point(-3, -2))).toList()
        ).area()
    )
        .as("area of translated triangle 5x3")
        .isEqualTo(7.5d);
  }
}
