'use client';

import { useState } from 'react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Textarea } from '@/components/ui/textarea';
import { Input } from '@/components/ui/input';
import { Checkbox } from '@/components/ui/checkbox';
import { Badge } from '@/components/ui/badge';
import { BookOpen, Loader2, Clock, Code, Target } from 'lucide-react';
import { useUserStore } from '@/store/useUserStore';

interface TutorialRequest {
  topic: string;
  complexity: string;
  language: string;
  sources: string[];
  focusArea: string;
  includeCodeExamples: boolean;
  includeExercises: boolean;
  maxSections: number;
  customPrompt: string;
}

interface TutorialResponse {
  success: boolean;
  title?: string;
  description?: string;
  content?: string;
  sections?: string[];
  codeExamples?: string[];
  exercises?: string[];
  sources?: string;
  estimatedTime?: string;
  error?: string;
}

export default function AITutorialGenerator() {
  const { tier } = useUserStore();
  const [isGenerating, setIsGenerating] = useState(false);
  const [tutorial, setTutorial] = useState<TutorialResponse | null>(null);
  const [request, setRequest] = useState<TutorialRequest>({
    topic: '',
    complexity: 'BEGINNER',
    language: 'JAVA',
    sources: ['java-official'],
    focusArea: '',
    includeCodeExamples: true,
    includeExercises: true,
    maxSections: 5,
    customPrompt: ''
  });

  const complexities = ['BEGINNER', 'INTERMEDIATE', 'ADVANCED'];
  const languages = ['JAVA', 'PYTHON', 'JAVASCRIPT', 'TYPESCRIPT', 'C++', 'GO', 'RUST'];
  
  const availableSources = [
    { id: 'java-official', name: 'Java Official Documentation', type: 'official' },
    { id: 'spring-docs', name: 'Spring Framework Documentation', type: 'official' },
    { id: 'oracle-tutorials', name: 'Oracle Java Tutorials', type: 'official' },
    { id: 'baeldung', name: 'Baeldung Java Guides', type: 'community' },
    { id: 'stackoverflow', name: 'Stack Overflow Top Answers', type: 'community' }
  ];

  const generateTutorial = async () => {
    if (!request.topic.trim()) {
      alert('Please enter a topic for the tutorial');
      return;
    }

    setIsGenerating(true);
    setTutorial(null);

    try {
      const response = await fetch('http://localhost:18080/api/ai/tutorial/generate', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(request)
      });

      const data = await response.json();
      setTutorial(data);
    } catch (error) {
      setTutorial({
        success: false,
        error: 'Failed to generate tutorial. Please try again.'
      });
    } finally {
      setIsGenerating(false);
    }
  };

  return (
    <div className="min-h-screen bg-background cyber-grid">
      <div className="container mx-auto px-4 py-8">
        <div className="max-w-6xl mx-auto">
          <div className="text-center mb-8">
            <h1 className="text-4xl font-bold bg-gradient-to-r from-primary to-secondary bg-clip-text text-transparent mb-4">
              AI Tutorial Generator
            </h1>
            <p className="text-xl text-muted-foreground">
              Generate comprehensive programming tutorials from trusted sources
            </p>
            <div className="flex items-center justify-center gap-2 mt-4">
              <Badge variant="secondary" className="bg-secondary/10 text-secondary">
                <BookOpen className="h-4 w-4 mr-1" />
                AI-Powered
              </Badge>
              <Badge variant="secondary" className="bg-secondary/10 text-secondary">
                <Target className="h-4 w-4 mr-1" />
                Trusted Sources
              </Badge>
            </div>
          </div>

          <div className="grid lg:grid-cols-2 gap-8">
            {/* Configuration Panel */}
            <Card className="bg-card border-border">
              <CardHeader>
                <CardTitle className="text-primary">Tutorial Configuration</CardTitle>
                <CardDescription>
                  Customize your tutorial generation parameters
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-6">
                {/* Topic */}
                <div>
                  <label className="block text-sm font-medium mb-2 text-foreground">
                    Topic *
                  </label>
                  <Input
                    value={request.topic}
                    onChange={(e) => setRequest({ ...request, topic: e.target.value })}
                    placeholder="e.g., Java Collections, React Hooks, Python Classes"
                    className="bg-card border-border"
                  />
                </div>

                {/* Complexity */}
                <div>
                  <label className="block text-sm font-medium mb-2 text-foreground">
                    Complexity Level
                  </label>
                  <Select value={request.complexity} onValueChange={(value) => setRequest({ ...request, complexity: value })}>
                    <SelectTrigger className="bg-card border-border">
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      {complexities.map(level => (
                        <SelectItem key={level} value={level}>
                          {level.charAt(0) + level.slice(1).toLowerCase()}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* Language */}
                <div>
                  <label className="block text-sm font-medium mb-2 text-foreground">
                    Programming Language
                  </label>
                  <Select value={request.language} onValueChange={(value) => setRequest({ ...request, language: value })}>
                    <SelectTrigger className="bg-card border-border">
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      {languages.map(lang => (
                        <SelectItem key={lang} value={lang}>
                          {lang.charAt(0) + lang.slice(1).toLowerCase()}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* Focus Area */}
                <div>
                  <label className="block text-sm font-medium mb-2 text-foreground">
                    Focus Area (Optional)
                  </label>
                  <Input
                    value={request.focusArea}
                    onChange={(e) => setRequest({ ...request, focusArea: e.target.value })}
                    placeholder="e.g., Best practices, Performance optimization"
                    className="bg-card border-border"
                  />
                </div>

                {/* Max Sections */}
                <div>
                  <label className="block text-sm font-medium mb-2 text-foreground">
                    Maximum Sections
                  </label>
                  <Select value={request.maxSections.toString()} onValueChange={(value) => setRequest({ ...request, maxSections: parseInt(value) })}>
                    <SelectTrigger className="bg-card border-border">
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="3">3 Sections</SelectItem>
                      <SelectItem value="5">5 Sections</SelectItem>
                      <SelectItem value="8">8 Sections</SelectItem>
                      <SelectItem value="10">10 Sections</SelectItem>
                    </SelectContent>
                  </Select>
                </div>

                {/* Include Options */}
                <div className="space-y-3">
                  <div className="flex items-center space-x-2">
                    <Checkbox
                      id="includeCode"
                      checked={request.includeCodeExamples}
                      onCheckedChange={(checked) => setRequest({ ...request, includeCodeExamples: checked as boolean })}
                    />
                    <label htmlFor="includeCode" className="text-sm text-foreground">
                      Include Code Examples
                    </label>
                  </div>
                  <div className="flex items-center space-x-2">
                    <Checkbox
                      id="includeExercises"
                      checked={request.includeExercises}
                      onCheckedChange={(checked) => setRequest({ ...request, includeExercises: checked as boolean })}
                    />
                    <label htmlFor="includeExercises" className="text-sm text-foreground">
                      Include Practice Exercises
                    </label>
                  </div>
                </div>

                {/* Custom Prompt */}
                <div>
                  <label className="block text-sm font-medium mb-2 text-foreground">
                    Custom Requirements (Optional)
                  </label>
                  <Textarea
                    value={request.customPrompt}
                    onChange={(e) => setRequest({ ...request, customPrompt: e.target.value })}
                    placeholder="Add any specific requirements or focus areas..."
                    className="bg-card border-border min-h-[100px]"
                  />
                </div>

                {/* Generate Button */}
                <Button
                  onClick={generateTutorial}
                  disabled={isGenerating || !request.topic.trim()}
                  className="w-full bg-primary text-background hover:bg-primary/90"
                >
                  {isGenerating ? (
                    <>
                      <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                      Generating Tutorial...
                    </>
                  ) : (
                    <>
                      <BookOpen className="h-4 w-4 mr-2" />
                      Generate Tutorial
                    </>
                  )}
                </Button>
              </CardContent>
            </Card>

            {/* Results Panel */}
            <div className="space-y-6">
              {tutorial && (
                <>
                  {tutorial.success ? (
                    <Card className="bg-card border-border">
                      <CardHeader>
                        <div className="flex items-start justify-between">
                          <div>
                            <CardTitle className="text-primary">{tutorial.title}</CardTitle>
                            <CardDescription className="mt-2">{tutorial.description}</CardDescription>
                          </div>
                          <div className="flex items-center gap-2">
                            <Badge variant="secondary" className="bg-secondary/10 text-secondary">
                              <Clock className="h-4 w-4 mr-1" />
                              {tutorial.estimatedTime}
                            </Badge>
                            <Badge variant="secondary" className="bg-secondary/10 text-secondary">
                              <Code className="h-4 w-4 mr-1" />
                              {request.language}
                            </Badge>
                          </div>
                        </div>
                      </CardHeader>
                      <CardContent>
                        <div className="prose prose-invert max-w-none">
                          <div className="whitespace-pre-wrap text-foreground">
                            {tutorial.content}
                          </div>
                        </div>

                        {tutorial.sections && tutorial.sections.length > 0 && (
                          <div className="mt-6">
                            <h4 className="text-lg font-semibold text-primary mb-3">Tutorial Sections</h4>
                            <div className="grid gap-2">
                              {tutorial.sections.map((section, index) => (
                                <div key={index} className="flex items-center gap-2 p-2 bg-muted/30 rounded-lg">
                                  <span className="text-primary font-mono">{index + 1}.</span>
                                  <span className="text-foreground">{section}</span>
                                </div>
                              ))}
                            </div>
                          </div>
                        )}

                        {tutorial.codeExamples && tutorial.codeExamples.length > 0 && (
                          <div className="mt-6">
                            <h4 className="text-lg font-semibold text-primary mb-3">Code Examples</h4>
                            <div className="space-y-3">
                              {tutorial.codeExamples.map((example, index) => (
                                <div key={index} className="p-3 bg-muted/30 rounded-lg">
                                  <pre className="text-sm text-foreground font-mono overflow-x-auto">
                                    {example}
                                  </pre>
                                </div>
                              ))}
                            </div>
                          </div>
                        )}

                        {tutorial.exercises && tutorial.exercises.length > 0 && (
                          <div className="mt-6">
                            <h4 className="text-lg font-semibold text-primary mb-3">Practice Exercises</h4>
                            <div className="space-y-2">
                              {tutorial.exercises.map((exercise, index) => (
                                <div key={index} className="p-3 bg-muted/30 rounded-lg">
                                  <span className="text-foreground">{exercise}</span>
                                </div>
                              ))}
                            </div>
                          </div>
                        )}

                        <div className="mt-6 pt-4 border-t border-border">
                          <p className="text-sm text-muted-foreground">
                            <strong>Sources:</strong> {tutorial.sources}
                          </p>
                        </div>
                      </CardContent>
                    </Card>
                  ) : (
                    <Card className="bg-destructive/10 border-destructive/20">
                      <CardContent className="p-6">
                        <p className="text-destructive text-center">
                          {tutorial.error}
                        </p>
                      </CardContent>
                    </Card>
                  )}
                </>
              )}

              {/* Trusted Sources Info */}
              <Card className="bg-card border-border">
                <CardHeader>
                  <CardTitle className="text-primary">Trusted Sources</CardTitle>
                  <CardDescription>
                    Tutorials are generated from verified documentation sources
                  </CardDescription>
                </CardHeader>
                <CardContent>
                  <div className="grid gap-2">
                    {availableSources.map(source => (
                      <div key={source.id} className="flex items-center justify-between p-2 bg-muted/30 rounded-lg">
                        <span className="text-foreground text-sm">{source.name}</span>
                        <Badge variant={source.type === 'official' ? 'default' : 'secondary'}>
                          {source.type}
                        </Badge>
                      </div>
                    ))}
                  </div>
                </CardContent>
              </Card>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
