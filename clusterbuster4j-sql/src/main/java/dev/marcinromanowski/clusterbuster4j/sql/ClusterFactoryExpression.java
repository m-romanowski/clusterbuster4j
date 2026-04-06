package dev.marcinromanowski.clusterbuster4j.sql;

import com.querydsl.core.types.Expression;
import com.querydsl.core.types.FactoryExpression;
import com.querydsl.core.types.FactoryExpressionBase;
import com.querydsl.core.types.Visitor;

import java.util.List;

final class ClusterFactoryExpression<T> extends FactoryExpressionBase<Cluster<T>> {

    private final List<Expression<?>> arguments;
    private final FactoryExpression<T> dataProjection;

    ClusterFactoryExpression(List<Expression<?>> arguments, FactoryExpression<T> dataProjection) {
        super(clusterType());
        this.arguments = arguments;
        this.dataProjection = dataProjection;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <T> Class<? extends Cluster<T>> clusterType() {
        return (Class) Cluster.class;
    }

    @Override
    public List<Expression<?>> getArgs() {
        return arguments;
    }

    @Override
    public <R, C> R accept(Visitor<R, C> visitor, C context) {
        return visitor.visit(this, context);
    }

    @Override
    public Cluster<T> newInstance(Object... args) {
        final Integer clusterSize = (Integer) args[0];
        final Number lng = (Number) args[1];
        final Number lat = (Number) args[2];

        final Object[] payload = new Object[args.length - 3];
        System.arraycopy(args, 3, payload, 0, payload.length);

        final T data = allNull(payload) ? null : dataProjection.newInstance(payload);
        return new Cluster<>(clusterSize, lng, lat, data);
    }

    private boolean allNull(Object[] payload) {
        for (Object value : payload) {
            if (value != null) {
                return false;
            }
        }
        return true;
    }

}
