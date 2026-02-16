# API URL Configuration Issue - Troubleshooting Guide

## Problem
The production application is making API calls to `https://41.230.29.221:3350/api/users/register` instead of the expected `https://api.sms2i.com.tn/api/users/register`.

## Root Cause Analysis
Based on the HAR log and codebase analysis, the issue is likely one of the following:

### 1. Environment Configuration Not Applied During Build
The production build might not be using the correct environment file replacement.

### 2. Server-Side Configuration Override
The production server might have a configuration that overrides the API URL.

### 3. Cached Build or DNS Issues
The build might be cached or there could be DNS resolution issues.

## Solutions

### Solution 1: Verify Build Configuration
Ensure the production build is using the correct environment:

```bash
# Build with production configuration explicitly
ng build --configuration=production

# Verify the build output contains the correct API URL
grep -r "api.sms2i.com.tn" dist/
```

### Solution 2: Check Server Configuration
If you're using a proxy server (nginx, apache, etc.), check for any proxy_pass or rewrite rules that might be redirecting API calls.

### Solution 3: Clear Build Cache and Rebuild
```bash
# Clear Angular build cache
rm -rf .angular/
rm -rf dist/
rm -rf node_modules/.cache/

# Clean install and rebuild
npm install
ng build --configuration=production
```

### Solution 4: Environment Variable Override
If your deployment process uses environment variables, ensure they're not overriding the API URL:

```bash
# Check for environment variables that might override API settings
echo $API_URL
echo $BACKEND_URL
```

### Solution 5: Add Runtime Configuration
Create a runtime configuration that can be updated without rebuilding:

1. Create `src/assets/config.json`:
```json
{
  "apiUrl": "https://api.sms2i.com.tn/api"
}
```

2. Modify the API config service to load from this file.

## Debugging Steps

1. **Check Browser Console**: The debug logs added to ApiConfigService will show which environment is loaded
2. **Network Tab**: Verify the API calls are going to the correct endpoint
3. **Build Verification**: Check the built files to ensure they contain the correct API URL
4. **Server Logs**: Check server access logs to see what requests are being made

## Immediate Fix
The debug logging has been added to help identify which environment configuration is being used. Check the browser console for logs from ApiConfigService.

## Long-term Solutions
1. Implement proper CI/CD pipeline with environment-specific builds
2. Use runtime configuration loading
3. Add monitoring to detect API URL misconfigurations
4. Implement health checks for API endpoints