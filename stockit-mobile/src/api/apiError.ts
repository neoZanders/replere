import axios from "axios";

export type ApiErrorItem = {
    code: string;
    message: string;
    field?: string | null;
};

export type ApiErrorResponse = {
    status: number;
    errors: ApiErrorItem[];
};

export function getApiErrors(
    error: unknown,
): ApiErrorItem[] {
    if (
        axios.isAxiosError<ApiErrorResponse>(error) &&
        error.response?.data?.errors
    ) {
        return error.response.data.errors;
    }

    return [];
}

export function getApiErrorMessage(
    error: unknown,
): string {
    const errors = getApiErrors(error);

    if (errors.length > 0) {
        return errors[0].message;
    }

    if (axios.isAxiosError(error)) {
        if (!error.response) {
            return "Could not connect to StockIt.";
        }
    }

    return "Something went wrong.";
}