package com.turisco.learning.adapter.in.graphql;

import com.turisco.learning.domain.exception.AnimalNotFoundException;
import com.turisco.learning.domain.exception.InvalidAnimalException;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

/**
 * Shows domain errors to GraphQL clients with a clear message instead of an internal error.
 */
@Component
class GraphQLExceptionResolver extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable exception, DataFetchingEnvironment environment) {
        if (exception instanceof InvalidAnimalException) {
            return GraphqlErrorBuilder.newError(environment)
                    .errorType(ErrorType.BAD_REQUEST)
                    .message(exception.getMessage())
                    .build();
        }
        if (exception instanceof AnimalNotFoundException) {
            return GraphqlErrorBuilder.newError(environment)
                    .errorType(ErrorType.NOT_FOUND)
                    .message(exception.getMessage())
                    .build();
        }
        return null;
    }
}
