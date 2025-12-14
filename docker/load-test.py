import asyncio
import aiohttp
import random
import time
import sys
from typing import List

async def send_one_request(session: aiohttp.ClientSession, base_url: str):
    """Send a single request"""
    # Randomly choose an API endpoint
    endpoint = random.choice(['hello', 'search', 'submit', 'error', 'slow'])

    try:
        if endpoint == 'hello':
            async with session.get(f"{base_url}/api/greeting/hello") as resp:
                await resp.text()

        elif endpoint == 'search':
            keyword = random.choice(['python', 'java', 'spring', 'api', 'test'])
            async with session.get(f"{base_url}/api/greeting/search", params={'keyword': keyword}) as resp:
                await resp.text()

        elif endpoint == 'submit':
            message = random.choice(['Hello', 'Test', 'Message'])
            async with session.post(f"{base_url}/api/greeting/submit", json={'message': message}) as resp:
                await resp.text()

        elif endpoint == 'error':
            async with session.get(f"{base_url}/api/greeting/error") as resp:
                await resp.text()

        else:  # slow
            async with session.get(f"{base_url}/api/greeting/slow") as resp:
                await resp.text()

    except Exception:
        pass  # Ignore all errors

async def send_requests_per_second(base_url: str, duration_minutes: int, min_requests: int, max_requests: int):
    """Send a random number of requests per second"""
    # Calculate end time
    end_time = time.time() + (duration_minutes * 60)

    # Create session
    async with aiohttp.ClientSession() as session:
        while time.time() < end_time:
            # Decide how many requests to send this second
            request_count = random.randint(min_requests, max_requests)

            # Create all request tasks for this second
            tasks = [
                send_one_request(session, base_url)
                for _ in range(request_count)
            ]

            # Send all requests concurrently
            await asyncio.gather(*tasks)

            # Wait until the next second
            await asyncio.sleep(1)

if __name__ == "__main__":
    # Default values
    url = 'http://localhost:8080'
    minutes = 5
    min_req = 5
    max_req = 20

    # Get settings from command line arguments
    if len(sys.argv) > 1:
        url = sys.argv[1]
    if len(sys.argv) > 2:
        minutes = int(sys.argv[2])
    if len(sys.argv) > 3:
        min_req = int(sys.argv[3])
    if len(sys.argv) > 4:
        max_req = int(sys.argv[4])

    print(f"Starting to send requests to {url}")
    print(f"Sending {min_req} to {max_req} requests per second")
    print(f"Running for {minutes} minutes...")

    # Run the async main routine
    asyncio.run(send_requests_per_second(url, minutes, min_req, max_req))
    print("Done!")
