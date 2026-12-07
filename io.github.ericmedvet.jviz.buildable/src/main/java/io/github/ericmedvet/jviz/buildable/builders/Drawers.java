/*-
 * ========================LICENSE_START=================================
 * jviz-buildable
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
package io.github.ericmedvet.jviz.buildable.builders;

import io.github.ericmedvet.jnb.core.Cacheable;
import io.github.ericmedvet.jnb.core.Discoverable;
import io.github.ericmedvet.jnb.core.Param;
import io.github.ericmedvet.jviz.core.drawer.Drawer;
import io.github.ericmedvet.jviz.core.drawer.Drawer.Arrangement;
import java.util.List;
import java.util.function.Function;

@Discoverable(prefixTemplate = "viz.drawer|d")
public class Drawers {

  private Drawers() {
  }

  @Cacheable
  public static <X, E> Drawer<X> composition(
      @Param("drawer") Drawer<E> drawer,
      @Param("f") Function<X, E> f
  ) {
    return drawer.on(f);
  }

  @Cacheable
  public static <E> Drawer<List<E>> multi(
      @Param("drawer") Drawer<E> drawer,
      @Param(value = "arrangement", dS = "horizontal") Arrangement arrangement
  ) {
    return drawer.multi(arrangement);
  }

  @Cacheable
  public static <E> Drawer<E> stacked(
      @Param("drawers") List<? extends Drawer<? super E>> drawers,
      @Param(value = "arrangement", dS = "vertical") Arrangement arrangement
  ) {
    return Drawer.stacked(drawers, arrangement);
  }
}
