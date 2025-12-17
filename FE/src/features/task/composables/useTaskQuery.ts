import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query';
import apiClient from '@/services/api'; 
import { taskKeys } from '@/shared/utils/query-keys';
import { computed } from 'vue';

// Placeholder Task Interface (Replace with generated type from '@/api/generated-types')
export interface Task {
  id: string;
  title: string;
  status: 'TODO' | 'IN_PROGRESS' | 'DONE';
  assigneeId?: string;
}

// Fetch Tasks implementation
const fetchTasks = async (): Promise<Task[]> => {
  // In a real scenario, use the generated API client: 
  // return api.tasks.getTasks();
  const response = await apiClient.get<Task[]>('/tasks');
  return response as any; // apiClient interceptor unwraps response, so this is just data
};

// Update Status implementation
const updateTaskStatus = async ({ id, status }: { id: string; status: Task['status'] }): Promise<Task> => {
    // return api.tasks.updateTask(id, { status });
  const response = await apiClient.patch<Task>(`/tasks/${id}`, { status });
  return response as any;
};

export const useTasks = () => {
    const queryClient = useQueryClient();

    // 1. Query: List Tasks
    const { data: tasks, isLoading, isError, error } = useQuery({
        queryKey: taskKeys.lists(),
        queryFn: fetchTasks,
    });

    // 2. Mutation: Update Status with Optimistic UI
    const updateStatusMutation = useMutation({
        mutationFn: updateTaskStatus,
        // When mutate is called:
        onMutate: async (newTodo) => {
            // Cancel any outgoing refetches (so they don't overwrite our optimistic update)
            await queryClient.cancelQueries({ queryKey: taskKeys.lists() });

            // Snapshot the previous value
            const previousTasks = queryClient.getQueryData<Task[]>(taskKeys.lists());

            // Optimistically update to the new value
            if (previousTasks) {
                queryClient.setQueryData<Task[]>(taskKeys.lists(), (old) => {
                    if (!old) return [];
                    return old.map(task => 
                        task.id === newTodo.id ? { ...task, status: newTodo.status } : task
                    );
                });
            }

            // Return a context object with the snapshotted value
            return { previousTasks };
        },
        // If the mutation fails, use the context returned from onMutate to roll back
        onError: (err, newTodo, context) => {
            if (context?.previousTasks) {
                queryClient.setQueryData(taskKeys.lists(), context.previousTasks);
            }
            console.error('Failed to update task status:', err);
        },
        // Always refetch after error or success:
        onSettled: () => {
             queryClient.invalidateQueries({ queryKey: taskKeys.lists() });
        },
    });

    return {
        tasks,
        isLoading,
        isError,
        error,
        updateStatusMutation,
        updateStatus: updateStatusMutation.mutate, // Helper alias
    };
};
