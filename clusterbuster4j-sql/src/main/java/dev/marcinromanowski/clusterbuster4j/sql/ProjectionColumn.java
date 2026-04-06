package dev.marcinromanowski.clusterbuster4j.sql;

import com.querydsl.core.types.Expression;
import com.querydsl.core.types.FactoryExpression;
import com.querydsl.core.types.Operation;
import com.querydsl.core.types.Ops;
import com.querydsl.core.types.Path;

import java.util.List;

record ProjectionColumn(Expression<?> expression, Path<?> path) {

    static List<ProjectionColumn> from(FactoryExpression<?> projection) {
        return projection.getArgs()
            .stream()
            .map(ProjectionColumn::from)
            .toList();
    }

    private static ProjectionColumn from(Expression<?> expression) {
        if (expression instanceof Path<?> path) {
            return new ProjectionColumn(expression, path);
        }

        if (expression instanceof Operation<?> operation && operation.getOperator() == Ops.ALIAS) {
            final var alias = operation.getArg(1);
            if (alias instanceof Path<?> path) {
                return new ProjectionColumn(expression, path);
            }
        }

        throw new IllegalArgumentException(
            "The base query projection can contain only paths or aliased expressions"
        );
    }

}
