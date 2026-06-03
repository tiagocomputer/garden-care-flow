/** @type {import('next').NextConfig} */
const nextConfig = {
  reactStrictMode: true,
  // Permite que o Next compile os pacotes TS do monorepo (sem pré-build).
  transpilePackages: ['@garden/types', '@garden/api-client'],
  eslint: {
    // O lint é executado por `pnpm lint`, não deve travar o build.
    ignoreDuringBuilds: true,
  },
};

export default nextConfig;
