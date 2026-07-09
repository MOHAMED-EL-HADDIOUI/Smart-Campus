from setuptools import setup, find_packages

with open("README.md", "r", encoding="utf-8") as fh:
    long_description = fh.read()

setup(
    name="smartcampus",
    version="4.0.0",
    author="SmartCampus Team",
    author_email="sdk@smartcampus.dev",
    description="Official SmartCampus Python SDK",
    long_description=long_description,
    long_description_content_type="text/markdown",
    url="https://github.com/smartcampus/sdk-python",
    project_urls={
        "Documentation": "https://docs.smartcampus.dev",
        "Bug Tracker": "https://github.com/smartcampus/sdk-python/issues",
        "Source Code": "https://github.com/smartcampus/sdk-python",
    },
    packages=find_packages(),
    classifiers=[
        "Development Status :: 5 - Production/Stable",
        "Intended Audience :: Developers",
        "License :: OSI Approved :: MIT License",
        "Operating System :: OS Independent",
        "Programming Language :: Python :: 3",
        "Programming Language :: Python :: 3.8",
        "Programming Language :: Python :: 3.9",
        "Programming Language :: Python :: 3.10",
        "Programming Language :: Python :: 3.11",
        "Programming Language :: Python :: 3.12",
        "Topic :: Software Development :: Libraries :: Python Modules",
    ],
    python_requires=">=3.8",
    install_requires=[],
    extras_require={
        "dev": [
            "pytest>=7.0.0",
            "pytest-cov>=4.0.0",
            "mypy>=1.0.0",
            "black>=23.0.0",
            "ruff>=0.1.0",
        ],
    },
    keywords=[
        "smartcampus",
        "api",
        "sdk",
        "university",
        "academic",
        "paas",
    ],
)
