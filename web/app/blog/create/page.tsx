'use client';

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Textarea } from '@/components/ui/textarea';
import { Badge } from '@/components/ui/badge';
import { Separator } from '@/components/ui/separator';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Alert, AlertDescription } from '@/components/ui/alert';
import { Loader2, Save, Eye, Edit3, Trash2, Plus, ArrowLeft } from 'lucide-react';

interface Blog {
  contentId?: string;
  slug: string;
  title: string;
  excerpt: string;
  content: string;
  tags: string[];
  categories: string[];
  featuredImage: string;
  status: 'DRAFT' | 'PUBLISHED';
  isFeatured: boolean;
  isPublic: boolean;
}

interface UserTier {
  tier: string;
  canCreateBlogs: boolean;
  maxBlogsPerMonth: number;
  blogsCreatedThisMonth: number;
}

export default function BlogAuthoringPage() {
  const router = useRouter();
  const [userTier, setUserTier] = useState<UserTier | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  
  const [blog, setBlog] = useState<Blog>({
    slug: '',
    title: '',
    excerpt: '',
    content: '',
    tags: [],
    categories: [],
    featuredImage: '',
    status: 'DRAFT',
    isFeatured: false,
    isPublic: true
  });
  
  const [tagInput, setTagInput] = useState('');
  const [categoryInput, setCategoryInput] = useState('');
  const [previewMode, setPreviewMode] = useState(false);

  useEffect(() => {
    checkUserTier();
  }, []);

  const checkUserTier = async () => {
    try {
      const response = await fetch('/api/blog-microservice/tier-info');
      if (response.ok) {
        const tierData = await response.json();
        setUserTier(tierData);
        
        if (!tierData.canCreateBlogs) {
          setError('You need a PREMIUM tier to create blogs. Upgrade now to unlock blog authoring features!');
        }
      } else {
        setError('Failed to check user tier. Please try again.');
      }
    } catch (err) {
      setError('Failed to check user tier. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleSave = async (publish: boolean = false) => {
    if (!userTier?.canCreateBlogs) {
      setError('You need a PREMIUM tier to save blogs.');
      return;
    }

    if (userTier.blogsCreatedThisMonth >= userTier.maxBlogsPerMonth) {
      setError(`You've reached your monthly limit of ${userTier.maxBlogsPerMonth} blogs. Upgrade to create more!`);
      return;
    }

    setSaving(true);
    setError(null);
    setSuccess(null);

    try {
      const blogData = {
        ...blog,
        status: publish ? 'PUBLISHED' : 'DRAFT'
      };

      const response = await fetch('/api/blog-microservice', {
        method: blog.contentId ? 'PUT' : 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(blogData),
      });

      if (response.ok) {
        const savedBlog = await response.json();
        setBlog(savedBlog);
        setSuccess(publish ? 'Blog published successfully!' : 'Blog saved as draft!');
        
        if (publish) {
          setTimeout(() => {
            router.push(`/blog/${savedBlog.slug}`);
          }, 2000);
        }
      } else {
        const errorData = await response.json();
        setError(errorData.error || 'Failed to save blog');
      }
    } catch (err) {
      setError('Failed to save blog. Please try again.');
    } finally {
      setSaving(false);
    }
  };

  const addTag = () => {
    if (tagInput.trim() && !blog.tags.includes(tagInput.trim())) {
      setBlog(prev => ({
        ...prev,
        tags: [...prev.tags, tagInput.trim()]
      }));
      setTagInput('');
    }
  };

  const removeTag = (tagToRemove: string) => {
    setBlog(prev => ({
      ...prev,
      tags: prev.tags.filter(tag => tag !== tagToRemove)
    }));
  };

  const addCategory = () => {
    if (categoryInput.trim() && !blog.categories.includes(categoryInput.trim())) {
      setBlog(prev => ({
        ...prev,
        categories: [...prev.categories, categoryInput.trim()]
      }));
      setCategoryInput('');
    }
  };

  const removeCategory = (categoryToRemove: string) => {
    setBlog(prev => ({
      ...prev,
      categories: prev.categories.filter(category => category !== categoryToRemove)
    }));
  };

  const generateSlug = (title: string) => {
    return title
      .toLowerCase()
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/(^-|-$)/g, '');
  };

  const handleTitleChange = (title: string) => {
    setBlog(prev => ({
      ...prev,
      title,
      slug: prev.slug || generateSlug(title)
    }));
  };

  const upgradeToPremium = () => {
    router.push('/pricing');
  };

  if (loading) {
    return (
      <div className="container mx-auto px-4 py-8">
        <div className="flex items-center justify-center">
          <Loader2 className="w-8 h-8 animate-spin" />
          <span className="ml-2">Loading...</span>
        </div>
      </div>
    );
  }

  if (!userTier?.canCreateBlogs) {
    return (
      <div className="container mx-auto px-4 py-8 max-w-4xl">
        <Card>
          <CardContent className="text-center py-12">
            <h1 className="text-3xl font-bold text-gray-900 mb-4">
              Upgrade to PREMIUM to Create Blogs
            </h1>
            <p className="text-lg text-gray-600 mb-8">
              Unlock blog authoring features and share your expertise with the Mazhai community.
            </p>
            
            <div className="space-y-4 mb-8">
              <div className="flex items-center justify-center space-x-4">
                <div className="text-center">
                  <h3 className="font-semibold text-green-600">FREE Tier</h3>
                  <p className="text-sm text-gray-500">View blogs with ads</p>
                </div>
                <ArrowLeft className="w-4 h-4 text-gray-400" />
                <div className="text-center">
                  <h3 className="font-semibold text-purple-600">PREMIUM Tier</h3>
                  <p className="text-sm text-gray-500">Create blogs, ad-free viewing</p>
                </div>
              </div>
            </div>
            
            <Button onClick={upgradeToPremium} className="bg-purple-600 hover:bg-purple-700">
              Upgrade to PREMIUM
            </Button>
          </CardContent>
        </Card>
      </div>
    );
  }

  return (
    <div className="container mx-auto px-4 py-8 max-w-4xl">
      {/* Header */}
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">
            {blog.contentId ? 'Edit Blog' : 'Create New Blog'}
          </h1>
          <p className="text-gray-600 mt-2">
            PREMIUM Tier • {userTier.blogsCreatedThisMonth}/{userTier.maxBlogsPerMonth} blogs this month
          </p>
        </div>
        
        <div className="flex space-x-2">
          <Button
            variant="outline"
            onClick={() => setPreviewMode(!previewMode)}
          >
            {previewMode ? <Edit3 className="w-4 h-4 mr-2" /> : <Eye className="w-4 h-4 mr-2" />}
            {previewMode ? 'Edit' : 'Preview'}
          </Button>
          
          <Button
            variant="outline"
            onClick={() => handleSave(false)}
            disabled={saving}
          >
            {saving ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Save className="w-4 h-4 mr-2" />}
            Save Draft
          </Button>
          
          <Button
            onClick={() => handleSave(true)}
            disabled={saving}
            className="bg-green-600 hover:bg-green-700"
          >
            {saving ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Plus className="w-4 h-4 mr-2" />}
            Publish
          </Button>
        </div>
      </div>

      {/* Alerts */}
      {error && (
        <Alert className="mb-6 border-red-200 bg-red-50">
          <AlertDescription className="text-red-800">{error}</AlertDescription>
        </Alert>
      )}
      
      {success && (
        <Alert className="mb-6 border-green-200 bg-green-50">
          <AlertDescription className="text-green-800">{success}</AlertDescription>
        </Alert>
      )}

      {previewMode ? (
        /* Preview Mode */
        <Card>
          <CardHeader>
            <div className="flex flex-wrap gap-2 mb-4">
              {blog.categories.map((category, index) => (
                <Badge key={index} variant="secondary">
                  {category}
                </Badge>
              ))}
              {blog.isFeatured && <Badge variant="default">Featured</Badge>}
            </div>
            
            <h1 className="text-4xl font-bold text-gray-900 mb-4">
              {blog.title || 'Untitled Blog'}
            </h1>
            
            <p className="text-lg text-gray-600 mb-4">
              {blog.excerpt || 'No excerpt provided'}
            </p>
            
            <div className="flex items-center gap-4 text-sm text-gray-500">
              <span>Dhamodaran</span>
              <span>•</span>
              <span>{new Date().toLocaleDateString()}</span>
              <span>•</span>
              <span>{Math.ceil(blog.content.length / 1000)} min read</span>
            </div>
          </CardHeader>
          
          {blog.featuredImage && (
            <div className="px-6 pb-6">
              <img
                src={blog.featuredImage}
                alt={blog.title}
                className="w-full h-64 object-cover rounded-lg"
              />
            </div>
          )}
          
          <CardContent>
            <div className="prose prose-lg max-w-none">
              <div dangerouslySetInnerHTML={{ __html: blog.content.replace(/\n/g, '<br />') }} />
            </div>
            
            <div className="flex flex-wrap gap-2 mt-8 pt-6 border-t">
              {blog.tags.map((tag, index) => (
                <Badge key={index} variant="outline">
                  #{tag}
                </Badge>
              ))}
            </div>
          </CardContent>
        </Card>
      ) : (
        /* Edit Mode */
        <div className="space-y-6">
          {/* Basic Information */}
          <Card>
            <CardHeader>
              <CardTitle>Basic Information</CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Title *
                </label>
                <Input
                  value={blog.title}
                  onChange={(e) => handleTitleChange(e.target.value)}
                  placeholder="Enter blog title"
                  className="w-full"
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  URL Slug
                </label>
                <Input
                  value={blog.slug}
                  onChange={(e) => setBlog(prev => ({ ...prev, slug: e.target.value }))}
                  placeholder="blog-url-slug"
                  className="w-full"
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Excerpt
                </label>
                <Textarea
                  value={blog.excerpt}
                  onChange={(e) => setBlog(prev => ({ ...prev, excerpt: e.target.value }))}
                  placeholder="Brief description of your blog"
                  rows={3}
                  className="w-full"
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Featured Image URL
                </label>
                <Input
                  value={blog.featuredImage}
                  onChange={(e) => setBlog(prev => ({ ...prev, featuredImage: e.target.value }))}
                  placeholder="https://example.com/image.jpg"
                  className="w-full"
                />
              </div>
            </CardContent>
          </Card>

          {/* Content */}
          <Card>
            <CardHeader>
              <CardTitle>Content</CardTitle>
            </CardHeader>
            <CardContent>
              <Textarea
                value={blog.content}
                onChange={(e) => setBlog(prev => ({ ...prev, content: e.target.value }))}
                placeholder="Write your blog content here..."
                rows={20}
                className="w-full"
              />
            </CardContent>
          </Card>

          {/* Tags and Categories */}
          <Card>
            <CardHeader>
              <CardTitle>Tags and Categories</CardTitle>
            </CardHeader>
            <CardContent className="space-y-6">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Tags
                </label>
                <div className="flex gap-2 mb-2">
                  <Input
                    value={tagInput}
                    onChange={(e) => setTagInput(e.target.value)}
                    placeholder="Add a tag"
                    onKeyPress={(e) => e.key === 'Enter' && (e.preventDefault(), addTag())}
                    className="flex-1"
                  />
                  <Button onClick={addTag} variant="outline">
                    <Plus className="w-4 h-4" />
                  </Button>
                </div>
                <div className="flex flex-wrap gap-2">
                  {blog.tags.map((tag, index) => (
                    <Badge key={index} variant="secondary" className="cursor-pointer">
                      #{tag}
                      <button
                        onClick={() => removeTag(tag)}
                        className="ml-1 text-red-500 hover:text-red-700"
                      >
                        ×
                      </button>
                    </Badge>
                  ))}
                </div>
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Categories
                </label>
                <div className="flex gap-2 mb-2">
                  <Input
                    value={categoryInput}
                    onChange={(e) => setCategoryInput(e.target.value)}
                    placeholder="Add a category"
                    onKeyPress={(e) => e.key === 'Enter' && (e.preventDefault(), addCategory())}
                    className="flex-1"
                  />
                  <Button onClick={addCategory} variant="outline">
                    <Plus className="w-4 h-4" />
                  </Button>
                </div>
                <div className="flex flex-wrap gap-2">
                  {blog.categories.map((category, index) => (
                    <Badge key={index} className="cursor-pointer">
                      {category}
                      <button
                        onClick={() => removeCategory(category)}
                        className="ml-1 text-red-500 hover:text-red-700"
                      >
                        ×
                      </button>
                    </Badge>
                  ))}
                </div>
              </div>
            </CardContent>
          </Card>

          {/* Publishing Options */}
          <Card>
            <CardHeader>
              <CardTitle>Publishing Options</CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="flex items-center space-x-4">
                <label className="flex items-center">
                  <input
                    type="checkbox"
                    checked={blog.isPublic}
                    onChange={(e) => setBlog(prev => ({ ...prev, isPublic: e.target.checked }))}
                    className="mr-2"
                  />
                  Public
                </label>
                
                <label className="flex items-center">
                  <input
                    type="checkbox"
                    checked={blog.isFeatured}
                    onChange={(e) => setBlog(prev => ({ ...prev, isFeatured: e.target.checked }))}
                    className="mr-2"
                  />
                  Featured
                </label>
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Status
                </label>
                <Select value={blog.status} onValueChange={(value) => setBlog(prev => ({ ...prev, status: value as 'DRAFT' | 'PUBLISHED' }))}>
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="DRAFT">Draft</SelectItem>
                    <SelectItem value="PUBLISHED">Published</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </CardContent>
          </Card>
        </div>
      )}
    </div>
  );
}
