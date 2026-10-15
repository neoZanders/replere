import { apiClient } from "@/api/client";

export async function getPantry() {
    const response =
        await apiClient.get(
            "/api/pantry",
        );

    return response.data;
}