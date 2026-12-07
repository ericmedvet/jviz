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

import java.util.Optional;

public record Line(double a, double b, double c) implements Entity {

  public static Line from(Point p1, Point p2) {
    if (p1.x() == p2.x()) {
      return new Line(1d, 0d, -p1.x());
    }
    if (p1.y() == p2.y()) {
      return new Line(0d, 1d, -p1.y());
    }
    double dX = (p2.x() - p1.x());
    double dY = (p2.y() - p1.y());
    return new Line(1d / dX, -1d / dY, -p1.x() / dX + p1.y() / dY);
  }

  public static Line from(Point point, double direction) {
    return from(point, point.sum(new Point(direction)));
  }

  public static Line from(Segment segment) {
    return from(segment.p1(), segment.p2());
  }

  public static Line from(double slope, double intercept) {
    return new Line(slope, -1, intercept);
  }

  public static Line from(Semiline semiline) {
    return from(semiline.point(), semiline.direction());
  }

  public boolean contains(Point p) {
    return a * p.x() + b * p.y() + c == 0;
  }

  public boolean contains(Segment s) {
    return contains(s.p1()) && contains(s.p2());
  }

  public Optional<Point> intersectionWith(Line other) {
    double determinant = a * other.b - other.a * b;
    if (Math.abs(determinant) < 1e-9) {
      return Optional.empty();
    }
    double x = (-c * other.b + other.c * b) / determinant;
    double y = (-a * other.c + other.a * c) / determinant;
    return Optional.of(new Point(x, y));
  }

  public Optional<Point> intersectionWith(Segment segment) {
    Optional<Point> oP = intersectionWith(from(segment));
    if (oP.isEmpty()) {
      return oP;
    }
    Point p = oP.orElseThrow();
    if (!segment.boundingBox().contains(p)) {
      return Optional.empty();
    }
    return oP;
  }

  public Optional<Point> intersectionWith(Semiline semiline) {
    Optional<Point> oP = intersectionWith(from(semiline));
    if (oP.isEmpty()) {
      return oP;
    }
    Point iP = oP.orElseThrow();
    if (Math.abs((iP.diff(semiline.point()).direction() - semiline.direction()) % (2 * Math.PI)) > Math.PI / 2d) {
      return Optional.empty();
    }
    return oP;
  }

  public boolean isParallelWith(Line other) {
    return intersectionWith(other).isEmpty();
  }

  public boolean isParallelWith(Semiline semiline) {
    return intersectionWith(from(semiline)).isEmpty();
  }

  public boolean isParallelWith(Segment segment) {
    return intersectionWith(from(segment)).isEmpty();
  }

  public double slope() {
    return -a / b;
  }

  public double interecept() {
    return -c / b;
  }

  @Override
  public String toString() {
    return "l(%.3fx+%.3fy+%.3f=0)".formatted(a, b, c);
  }
}
