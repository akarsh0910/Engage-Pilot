// frontend/src/app/dashboard/page.tsx
"use client";

import { useAuth } from "@/context/AuthContext";

export default function DashboardPage() {
  const { workspaceId, userId } = useAuth();

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-bold tracking-tight text-gray-900">Dashboard</h1>
        <p className="mt-2 text-sm text-gray-500">
          Welcome to your creator workspace.
        </p>
      </header>

      {/* System Info Cards */}
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
        <div className="overflow-hidden rounded-lg bg-white shadow">
          <div className="p-5">
            <div className="flex items-center">
              <div className="w-0 flex-1">
                <dl>
                  <dt className="truncate text-sm font-medium text-gray-500">Active Workspace ID</dt>
                  <dd className="mt-1 text-sm font-mono text-gray-900">{workspaceId}</dd>
                </dl>
              </div>
            </div>
          </div>
        </div>
        <div className="overflow-hidden rounded-lg bg-white shadow">
          <div className="p-5">
            <div className="flex items-center">
              <div className="w-0 flex-1">
                <dl>
                  <dt className="truncate text-sm font-medium text-gray-500">User ID</dt>
                  <dd className="mt-1 text-sm font-mono text-gray-900">{userId}</dd>
                </dl>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Workflows Placeholder Section */}
      <div className="mt-8">
        <div className="sm:flex sm:items-center">
          <div className="sm:flex-auto">
            <h2 className="text-xl font-semibold text-gray-900">Active Workflows</h2>
            <p className="mt-2 text-sm text-gray-700">
              A list of all your automated comment and DM triggers.
            </p>
          </div>
          <div className="mt-4 sm:ml-16 sm:mt-0 sm:flex-none">
            <button
              type="button"
              className="block rounded-md bg-blue-600 px-3 py-2 text-center text-sm font-semibold text-white shadow-sm hover:bg-blue-500 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-blue-600"
            >
              Create workflow
            </button>
          </div>
        </div>
        
        {/* Empty State */}
        <div className="mt-8 overflow-hidden rounded-lg border border-gray-200 bg-white shadow">
          <div className="px-4 py-12 text-center sm:px-6 lg:px-8">
            <h3 className="mt-2 text-sm font-semibold text-gray-900">No workflows</h3>
            <p className="mt-1 text-sm text-gray-500">Get started by creating a new automation workflow.</p>
          </div>
        </div>
      </div>
    </div>
  );
}