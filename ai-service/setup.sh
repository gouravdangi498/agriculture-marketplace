#!/bin/bash
# AI Service Setup Script

echo "🤖 Setting up AI Price Prediction Service..."

# Create virtual environment
python3 -m venv venv

# Activate virtual environment
source venv/bin/activate

# Install dependencies
pip install -r requirements.txt

echo "✅ Setup complete!"
echo ""
echo "To start the AI service:"
echo "  1. source venv/bin/activate"
echo "  2. python app.py"
echo ""
echo "AI Service will run on: http://localhost:5000"